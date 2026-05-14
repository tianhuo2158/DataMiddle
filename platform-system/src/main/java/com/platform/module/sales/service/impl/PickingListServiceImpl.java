package com.platform.module.sales.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.exception.BusinessException;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.entity.StockLock;
import com.platform.module.inventory.mapper.StockLockMapper;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.ProductMapper;
import com.platform.module.sales.dto.PickingListDTO;
import com.platform.module.sales.entity.PickingList;
import com.platform.module.sales.entity.PickingListItem;
import com.platform.module.sales.entity.SalesOrder;
import com.platform.module.sales.entity.SalesOrderItem;
import com.platform.module.sales.mapper.PickingListItemMapper;
import com.platform.module.sales.mapper.PickingListMapper;
import com.platform.module.sales.mapper.SalesOrderItemMapper;
import com.platform.module.sales.mapper.SalesOrderMapper;
import com.platform.module.sales.service.PickingListService;
import com.platform.module.sales.vo.PickingListItemVO;
import com.platform.module.sales.vo.PickingListVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 拣货单Service实现类
 *
 * @author platform
 * @since 2026-01-21
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PickingListServiceImpl implements PickingListService {

    private final PickingListMapper pickingListMapper;
    private final PickingListItemMapper pickingListItemMapper;
    private final SalesOrderMapper salesOrderMapper;
    private final SalesOrderItemMapper salesOrderItemMapper;
    private final StockMapper stockMapper;
    private final StockLockMapper stockLockMapper;
    private final ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long generateFromOrder(Long orderId) {
        log.info("开始生成拣货单, 销售订单ID: {}", orderId);

        // 1. 查询销售订单
        SalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }

        // 2. 验证订单状态（必须是已审核状态 status=1）
        if (order.getStatus() != 1) {
            throw new BusinessException("只有已审核订单才能生成拣货单，当前状态: " + order.getStatus());
        }

        // 3. 检查是否已生成拣货单
        LambdaQueryWrapper<PickingList> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PickingList::getOrderId, orderId)
                .ne(PickingList::getStatus, 9); // 排除已取消的
        Long existCount = pickingListMapper.selectCount(queryWrapper);
        if (existCount > 0) {
            throw new BusinessException("该订单已生成拣货单");
        }

        // 4. 查询订单明细
        LambdaQueryWrapper<SalesOrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(SalesOrderItem::getOrderId, orderId);
        List<SalesOrderItem> orderItems = salesOrderItemMapper.selectList(itemWrapper);
        if (orderItems == null || orderItems.isEmpty()) {
            throw new BusinessException("订单明细为空");
        }

        // 5. 检查库存并预占
        for (SalesOrderItem orderItem : orderItems) {
            // 查询可用库存
            LambdaQueryWrapper<Stock> stockWrapper = new LambdaQueryWrapper<>();
            stockWrapper.eq(Stock::getProductId, orderItem.getProductId())
                    .eq(Stock::getWarehouseId, order.getWarehouseId())
                    .gt(Stock::getAvailableQuantity, 0);
            Stock stock = stockMapper.selectOne(stockWrapper);

            if (stock == null || stock.getAvailableQuantity() < orderItem.getQuantity()) {
                Product product = productMapper.selectById(orderItem.getProductId());
                String productName = product != null ? product.getProductName() : "未知商品";
                throw new BusinessException(String.format("商品 %s 库存不足，需要: %d, 可用: %d",
                        productName, orderItem.getQuantity(), stock != null ? stock.getAvailableQuantity() : 0));
            }

            // 创建库存锁定记录
            StockLock stockLock = new StockLock();
            stockLock.setWarehouseId(order.getWarehouseId());
            stockLock.setProductId(orderItem.getProductId());
            stockLock.setLockQty(new BigDecimal(orderItem.getQuantity()));
            stockLock.setUnlockedQty(BigDecimal.ZERO);
            stockLock.setDocType("PICKING"); // 拣货锁定
            stockLock.setDocNo(order.getOrderNo());
            stockLock.setStatus(1); // 锁定中
            stockLock.setLockTime(LocalDateTime.now());
            stockLock.setRemark("销售订单拣货锁定");
            stockLockMapper.insert(stockLock);

            // 更新库存可用数量
            stock.setAvailableQuantity(stock.getAvailableQuantity() - orderItem.getQuantity());
            stock.setLockedQuantity(stock.getLockedQuantity() + orderItem.getQuantity());
            stockMapper.updateById(stock);

            log.info("库存预占成功 - 商品ID: {}, 锁定数量: {}, 剩余可用: {}",
                    orderItem.getProductId(), orderItem.getQuantity(), stock.getAvailableQuantity());
        }

        // 6. 创建拣货单
        PickingList pickingList = new PickingList();
        pickingList.setPickingNo(generatePickingNo());
        pickingList.setOrderId(orderId);
        pickingList.setOrderNo(order.getOrderNo());
        pickingList.setWarehouseId(order.getWarehouseId());
        pickingList.setStatus(0); // 待拣货
        pickingList.setTotalQuantity(new BigDecimal(orderItems.stream().mapToInt(SalesOrderItem::getQuantity).sum()));
        pickingList.setPickedQuantity(BigDecimal.ZERO);
        pickingList.setRemark("系统自动生成");
        pickingListMapper.insert(pickingList);

        // 7. 创建拣货单明细
        for (SalesOrderItem orderItem : orderItems) {
            PickingListItem item = new PickingListItem();
            item.setPickingListId(pickingList.getId());
            item.setProductId(orderItem.getProductId());
            item.setProductCode(orderItem.getProductCode());
            item.setProductName(orderItem.getProductName());
            item.setRequiredQuantity(new BigDecimal(orderItem.getQuantity()));
            item.setPickedQuantity(BigDecimal.ZERO);
            item.setStatus(0); // 待拣货
            pickingListItemMapper.insert(item);
        }

        // 8. 更新销售订单状态为待拣货
        order.setStatus(2); // 待拣货
        salesOrderMapper.updateById(order);

        log.info("拣货单生成成功 - ID: {}, 单号: {}, 总数量: {}",
                pickingList.getId(), pickingList.getPickingNo(), pickingList.getTotalQuantity());

        return pickingList.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer batchGenerate(Long[] orderIds) {
        log.info("批量生成拣货单, 订单数: {}", orderIds.length);

        int successCount = 0;
        for (Long orderId : orderIds) {
            try {
                generateFromOrder(orderId);
                successCount++;
            } catch (Exception e) {
                log.error("订单 {} 生成拣货单失败: {}", orderId, e.getMessage());
            }
        }

        log.info("批量生成完成, 成功: {}, 失败: {}", successCount, orderIds.length - successCount);
        return successCount;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startPicking(Long pickingId) {
        log.info("开始拣货, 拣货单ID: {}", pickingId);

        PickingList pickingList = pickingListMapper.selectById(pickingId);
        if (pickingList == null) {
            throw new BusinessException("拣货单不存在");
        }

        if (pickingList.getStatus() != 0) {
            throw new BusinessException("只有待拣货状态才能开始拣货");
        }

        pickingList.setStatus(1); // 拣货中
        pickingList.setPickingStartTime(LocalDateTime.now());
        pickingListMapper.updateById(pickingList);

        log.info("拣货已开始 - 拣货单号: {}", pickingList.getPickingNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completePicking(Long pickingId) {
        log.info("完成拣货, 拣货单ID: {}", pickingId);

        PickingList pickingList = pickingListMapper.selectById(pickingId);
        if (pickingList == null) {
            throw new BusinessException("拣货单不存在");
        }

        if (pickingList.getStatus() != 1) {
            throw new BusinessException("只有拣货中状态才能完成拣货");
        }


        // 验证所有明细都已拣货
        LambdaQueryWrapper<PickingListItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(PickingListItem::getPickingListId, pickingId);
        List<PickingListItem> items = pickingListItemMapper.selectList(itemWrapper);

        BigDecimal totalPicked = items.stream()
                .map(PickingListItem::getPickedQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        pickingList.setStatus(2); // 已完成
        pickingList.setPickedQuantity(totalPicked);
        pickingList.setPickingEndTime(LocalDateTime.now());
        pickingListMapper.updateById(pickingList);

        // 更新销售订单状态为待出库
        SalesOrder order = salesOrderMapper.selectById(pickingList.getOrderId());
        if (order != null) {
            order.setStatus(3); // 待出库
            salesOrderMapper.updateById(order);
        }

        log.info("拣货已完成 - 拣货单号: {}, 拣货数量: {}", pickingList.getPickingNo(), totalPicked);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelPicking(Long pickingId, String reason) {
        log.info("取消拣货, 拣货单ID: {}, 原因: {}", pickingId, reason);

        PickingList pickingList = pickingListMapper.selectById(pickingId);
        if (pickingList == null) {
            throw new BusinessException("拣货单不存在");
        }

        if (pickingList.getStatus() == 2) {
            throw new BusinessException("已完成的拣货单不能取消");
        }

        if (pickingList.getStatus() == 9) {
            throw new BusinessException("拣货单已取消");
        }

        // 释放库存锁定
        LambdaQueryWrapper<StockLock> lockWrapper = new LambdaQueryWrapper<>();
        lockWrapper.eq(StockLock::getBusinessId, pickingList.getOrderId())
                .eq(StockLock::getLockType, "PICKING")
                .eq(StockLock::getStatus, 0);
        List<StockLock> locks = stockLockMapper.selectList(lockWrapper);

        for (StockLock lock : locks) {
            // 恢复库存可用数量
            LambdaQueryWrapper<Stock> stockWrapper = new LambdaQueryWrapper<>();
            stockWrapper.eq(Stock::getProductId, lock.getProductId())
                    .eq(Stock::getWarehouseId, lock.getWarehouseId());
            Stock stock = stockMapper.selectOne(stockWrapper);
            
            if (stock != null) {
                // 解锁数量（BigDecimal转Integer）
                int unlockQty = lock.getLockQty().intValue();
                stock.setAvailableQuantity(stock.getAvailableQuantity() + unlockQty);
                stock.setLockedQuantity(stock.getLockedQuantity() - unlockQty);
                stockMapper.updateById(stock);
            }

            // 更新锁定记录为已释放
            lock.setStatus(2); // 已释放
            lock.setUnlockTime(LocalDateTime.now());
            stockLockMapper.updateById(lock);

            log.info("库存锁定已释放 - 商品ID: {}, 数量: {}", lock.getProductId(), lock.getLockQty());
        }

        // 更新拣货单状态
        pickingList.setStatus(9); // 已取消
        pickingList.setRemark(reason);
        pickingListMapper.updateById(pickingList);

        // 恢复销售订单状态
        SalesOrder order = salesOrderMapper.selectById(pickingList.getOrderId());
        if (order != null && order.getStatus() == 2) {
            order.setStatus(1); // 恢复为已审核
            salesOrderMapper.updateById(order);
        }

        log.info("拣货已取消 - 拣货单号: {}", pickingList.getPickingNo());
    }

    @Override
    public PickingListVO getById(Long id) {
        PickingList pickingList = pickingListMapper.selectById(id);
        if (pickingList == null) {
            return null;
        }

        PickingListVO vo = new PickingListVO();
        BeanUtils.copyProperties(pickingList, vo);


        // 查询明细
        LambdaQueryWrapper<PickingListItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(PickingListItem::getPickingListId, id);
        List<PickingListItem> items = pickingListItemMapper.selectList(itemWrapper);

        List<PickingListItemVO> itemVOs = items.stream().map(item -> {
            PickingListItemVO itemVO = new PickingListItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList());

        vo.setItems(itemVOs);
        return vo;
    }

    @Override
    public Page<PickingListVO> page(Integer current, Integer size, Integer status, String pickingNo, Long orderId) {
        Page<PickingList> page = new Page<>(current, size);
        LambdaQueryWrapper<PickingList> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(PickingList::getStatus, status);
        }
        if (pickingNo != null && !pickingNo.isEmpty()) {
            wrapper.like(PickingList::getPickingNo, pickingNo);
        }
        if (orderId != null) {
            wrapper.eq(PickingList::getOrderId, orderId);
        }

        wrapper.orderByDesc(PickingList::getCreateTime);

        Page<PickingList> pickingPage = pickingListMapper.selectPage(page, wrapper);

        Page<PickingListVO> voPage = new Page<>(pickingPage.getCurrent(), pickingPage.getSize(), pickingPage.getTotal());
        List<PickingListVO> voList = pickingPage.getRecords().stream().map(picking -> {
            PickingListVO vo = new PickingListVO();
            BeanUtils.copyProperties(picking, vo);
            return vo;
        }).collect(Collectors.toList());

        voPage.setRecords(voList);
        return voPage;
    }

    /**
     * 生成拣货单号
     */
    private String generatePickingNo() {
        String prefix = "PK";
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = String.format("%04d", (int) (Math.random() * 10000));
        return prefix + datePart + randomPart;
    }
}
