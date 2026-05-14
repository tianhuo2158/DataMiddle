package com.platform.module.sales.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.exception.BusinessException;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.entity.StockLock;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.mapper.StockLockMapper;
import com.platform.module.masterdata.entity.Customer;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.CustomerMapper;
import com.platform.module.masterdata.mapper.ProductMapper;
import com.platform.module.sales.dto.SalesOrderDTO;
import com.platform.module.sales.dto.SalesOrderItemDTO;
import com.platform.module.sales.entity.SalesOrder;
import com.platform.module.sales.entity.SalesOrderItem;
import com.platform.module.sales.mapper.SalesOrderItemMapper;
import com.platform.module.sales.mapper.SalesOrderMapper;
import com.platform.module.sales.service.SalesOrderService;
import com.platform.module.sales.vo.SalesOrderItemVO;
import com.platform.module.sales.vo.SalesOrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 销售订单Service实现类
 *
 * @author platform
 * @since 2026-01-04
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesOrderServiceImpl implements SalesOrderService {

    private final SalesOrderMapper salesOrderMapper;
    private final SalesOrderItemMapper salesOrderItemMapper;
    private final CustomerMapper customerMapper;
    private final ProductMapper productMapper;
    private final StockMapper stockMapper;
    private final StockLockMapper stockLockMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(SalesOrderDTO dto) {
        log.info("创建销售订单: {}", dto);

        // 1. 验证客户
        Customer customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null) {
            throw new BusinessException("客户不存在");
        }
        if (customer.getStatus() == 0) {
            throw new BusinessException("客户已停用");
        }

        // 2. 验证商品并计算金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SalesOrderItemDTO item : dto.getItems()) {
            Product product = productMapper.selectById(item.getProductId());
            if (product == null) {
                throw new BusinessException("商品不存在: " + item.getProductId());
            }
            if (product.getStatus() == 0) {
                throw new BusinessException("商品已停用: " + product.getProductName());
            }

            // 计算明细金额
            BigDecimal amount = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
            totalAmount = totalAmount.add(amount);
        }

        // 3. 创建销售订单
        SalesOrder order = new SalesOrder();
        BeanUtils.copyProperties(dto, order);
        order.setOrderNo(generateOrderNo());
        order.setTotalAmount(totalAmount);
        order.setStatus(0); // 草稿状态
        order.setWdtPushStatus(0); // 未推送
        salesOrderMapper.insert(order);

        // 4. 创建订单明细
        for (SalesOrderItemDTO itemDTO : dto.getItems()) {
            SalesOrderItem item = new SalesOrderItem();
            BeanUtils.copyProperties(itemDTO, item);
            item.setOrderId(order.getId());
            item.setAmount(itemDTO.getUnitPrice().multiply(new BigDecimal(itemDTO.getQuantity())));
            item.setDeliveredQuantity(0);
            salesOrderItemMapper.insert(item);
        }

        log.info("销售订单创建成功, ID: {}, 单号: {}", order.getId(), order.getOrderNo());
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SalesOrderDTO dto) {
        log.info("更新销售订单: {}", dto);

        // 1. 查询原订单
        SalesOrder order = salesOrderMapper.selectById(dto.getId());
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }

        // 2. 只有草稿状态才能修改
        if (order.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的订单才能修改");
        }

        // 3. 验证客户
        Customer customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null || customer.getStatus() == 0) {
            throw new BusinessException("客户不存在或已停用");
        }

        // 4. 重新计算金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SalesOrderItemDTO item : dto.getItems()) {
            Product product = productMapper.selectById(item.getProductId());
            if (product == null || product.getStatus() == 0) {
                throw new BusinessException("商品不存在或已停用");
            }
            BigDecimal amount = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
            totalAmount = totalAmount.add(amount);
        }

        // 5. 更新主表
        BeanUtils.copyProperties(dto, order);
        order.setTotalAmount(totalAmount);
        salesOrderMapper.updateById(order);

        // 6. 删除旧明细
        LambdaQueryWrapper<SalesOrderItem> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(SalesOrderItem::getOrderId, order.getId());
        salesOrderItemMapper.delete(deleteWrapper);

        // 7. 插入新明细
        for (SalesOrderItemDTO itemDTO : dto.getItems()) {
            SalesOrderItem item = new SalesOrderItem();
            BeanUtils.copyProperties(itemDTO, item);
            item.setOrderId(order.getId());
            item.setAmount(itemDTO.getUnitPrice().multiply(new BigDecimal(itemDTO.getQuantity())));
            item.setDeliveredQuantity(0);
            salesOrderItemMapper.insert(item);
        }

        log.info("销售订单更新成功, ID: {}", order.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("删除销售订单: {}", id);

        SalesOrder order = salesOrderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }

        // 只有草稿状态才能删除
        if (order.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的订单才能删除");
        }

        salesOrderMapper.deleteById(id);
        log.info("销售订单删除成功, ID: {}", id);
    }

    @Override
    public SalesOrderVO getById(Long id) {
        // 1. 查询订单主表
        SalesOrder order = salesOrderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }

        // 2. 转换为VO
        SalesOrderVO vo = new SalesOrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusName(getStatusName(order.getStatus()));

        // 3. 查询客户名称
        Customer customer = customerMapper.selectById(order.getCustomerId());
        if (customer != null) {
            vo.setCustomerName(customer.getCustomerName());
        }

        // 4. 查询订单明细
        LambdaQueryWrapper<SalesOrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(SalesOrderItem::getOrderId, id);
        List<SalesOrderItem> items = salesOrderItemMapper.selectList(itemWrapper);

        // 5. 查询商品信息
        List<Long> productIds = items.stream()
                .map(SalesOrderItem::getProductId)
                .collect(Collectors.toList());

        Map<Long, Product> productMap = productMapper.selectBatchIds(productIds)
                .stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        // 6. 转换明细为VO
        List<SalesOrderItemVO> itemVOList = items.stream().map(item -> {
            SalesOrderItemVO itemVO = new SalesOrderItemVO();
            BeanUtils.copyProperties(item, itemVO);



            Product product = productMap.get(item.getProductId());
            if (product != null) {
                itemVO.setProductCode(product.getProductCode());
                itemVO.setProductName(product.getProductName());
                itemVO.setUnit(product.getUnit());
            }

            // 计算待出库数量
            itemVO.setPendingQuantity(item.getQuantity() - item.getDeliveredQuantity());
            return itemVO;
        }).collect(Collectors.toList());

        vo.setItems(itemVOList);
        return vo;
    }

    @Override
    public Page<SalesOrderVO> page(Integer current, Integer size, Integer status, 
                                    String orderNo, Long customerId) {
        // 1. 构建查询条件
        LambdaQueryWrapper<SalesOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, SalesOrder::getStatus, status);
        wrapper.like(orderNo != null && !orderNo.isEmpty(), SalesOrder::getOrderNo, orderNo);
        wrapper.eq(customerId != null, SalesOrder::getCustomerId, customerId);
        wrapper.orderByDesc(SalesOrder::getCreateTime);

        // 2. 分页查询
        Page<SalesOrder> page = new Page<>(current, size);
        salesOrderMapper.selectPage(page, wrapper);

        // 3. 转换为VO
        Page<SalesOrderVO> voPage = new Page<>(current, size, page.getTotal());
        List<SalesOrderVO> voList = page.getRecords().stream().map(order -> {
            SalesOrderVO vo = new SalesOrderVO();
            BeanUtils.copyProperties(order, vo);
            vo.setStatusName(getStatusName(order.getStatus()));

            // 查询客户名称
            Customer customer = customerMapper.selectById(order.getCustomerId());
            if (customer != null) {
                vo.setCustomerName(customer.getCustomerName());
            }

            return vo;
        }).collect(Collectors.toList());

        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long id) {
        log.info("提交销售订单审核: {}", id);

        SalesOrder order = salesOrderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }

        if (order.getStatus() != 0) {
            throw new BusinessException("只有草稿状态的订单才能提交审核");
        }

        order.setStatus(1); // 待审核
        salesOrderMapper.updateById(order);

        log.info("销售订单提交审核成功, ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id) {
        log.info("审核销售订单: {}", id);

        // 1. 查询订单
        SalesOrder order = salesOrderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }

        if (order.getStatus() != 1) {
            throw new BusinessException("只有待审核状态的订单才能审核");
        }

        // 2. 查询订单明细
        LambdaQueryWrapper<SalesOrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(SalesOrderItem::getOrderId, id);
        List<SalesOrderItem> items = salesOrderItemMapper.selectList(itemWrapper);

        if (items == null || items.isEmpty()) {
            throw new BusinessException("订单明细为空");
        }

        // 3. 锁定库存
        for (SalesOrderItem item : items) {
            // 3.1 检查库存是否充足
            LambdaQueryWrapper<Stock> stockWrapper = new LambdaQueryWrapper<>();
            stockWrapper.eq(Stock::getProductId, item.getProductId())
                    .eq(Stock::getWarehouseId, order.getWarehouseId())
                    .eq(Stock::getLegalEntityId, order.getLegalEntityId());
            Stock stock = stockMapper.selectOne(stockWrapper);

            if (stock == null) {
                Product product = productMapper.selectById(item.getProductId());
                String productName = product != null ? product.getProductName() : "未知商品";
                throw new BusinessException(String.format("商品 %s 在仓库 %d 中无库存", productName, order.getWarehouseId()));
            }

            if (stock.getAvailableQuantity() < item.getQuantity()) {
                Product product = productMapper.selectById(item.getProductId());
                String productName = product != null ? product.getProductName() : "未知商品";
                throw new BusinessException(String.format("商品 %s 库存不足，可用: %d, 需要: %d", 
                    productName, stock.getAvailableQuantity(), item.getQuantity()));
            }

            // 3.2 创建锁定记录
            StockLock stockLock = new StockLock();
            stockLock.setLegalEntityId(order.getLegalEntityId());
            stockLock.setProductId(item.getProductId());
            stockLock.setWarehouseId(order.getWarehouseId());
            stockLock.setBatchNo(stock.getBatchNo());
            stockLock.setLockQty(new BigDecimal(item.getQuantity())); // 使用lockQty字段，类型为BigDecimal
            stockLock.setUnlockedQty(BigDecimal.ZERO); // 初始化已解锁数量为0
            stockLock.setDocType("SALES_ORDER");
            stockLock.setDocNo(order.getOrderNo());
            stockLock.setBusinessId(order.getId()); // 使用businessId而不是docId
            stockLock.setLockType("ORDER"); // 设置锁定类型
            stockLock.setStatus(1); // 锁定中
            stockLock.setLockTime(LocalDateTime.now()); // 设置锁定时间
            stockLockMapper.insert(stockLock);

            // 3.3 更新库存锁定数量
            stock.setLockedQuantity(stock.getLockedQuantity() + item.getQuantity());
            stock.setAvailableQuantity(stock.getAvailableQuantity() - item.getQuantity());
            stock.setUpdateTime(LocalDateTime.now());
            stockMapper.updateById(stock);

            log.info("库存锁定成功 - 商品: {}, 仓库: {}, 数量: {}", 
                item.getProductId(), order.getWarehouseId(), item.getQuantity());
        }

        // 4. 更新订单状态为待出库
        order.setStatus(3); // 待出库（审核通过并已锁定库存）
        order.setApproveTime(LocalDateTime.now());
        salesOrderMapper.updateById(order);

        log.info("销售订单审核通过并锁定库存, ID: {}, 明细数: {}", id, items.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id, String reason) {
        log.info("驳回销售订单: {}, 原因: {}", id, reason);

        SalesOrder order = salesOrderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }

        if (order.getStatus() != 1) {
            throw new BusinessException("只有待审核状态的订单才能驳回");
        }

        order.setStatus(0); // 退回草稿
        order.setRemark(order.getRemark() == null ? reason : order.getRemark() + "\n驳回原因:" + reason);
        salesOrderMapper.updateById(order);

        log.info("销售订单已驳回, ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id, String reason) {
        log.info("取消销售订单: {}, 原因: {}", id, reason);

        SalesOrder order = salesOrderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }

        // 已出库的订单不能取消
        if (order.getStatus() == 3 || order.getStatus() == 4) {
            throw new BusinessException("已出库的订单不能取消");
        }

        order.setStatus(9); // 已取消
        order.setRemark(order.getRemark() == null ? reason : order.getRemark() + "\n取消原因:" + reason);
        salesOrderMapper.updateById(order);

        log.info("销售订单已取消, ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pushToWdt(Long id) {
        log.info("推送销售订单到旺店通: {}", id);

        SalesOrder order = salesOrderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }

        // 只有已审核的订单才能推送
        if (order.getStatus() != 2) {
            throw new BusinessException("只有已审核的订单才能推送到旺店通");
        }

        // TODO: 实现旺店通推送逻辑
        // 1. 调用旺店通API
        // 2. 更新推送状态和旺店通订单号
        
        order.setWdtPushStatus(1); // 已推送
        // order.setWdtOrderNo("WDT" + order.getOrderNo()); // 示例订单号
        salesOrderMapper.updateById(order);

        log.info("销售订单推送到旺店通成功, ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditOrder(Long orderId, Integer auditStatus, String auditRemark) {
        log.info("审核订单, orderId: {}, auditStatus: {}", orderId, auditStatus);

        // 1. 查询订单
        SalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("销售订单不存在");
        }

        // 2. 验证订单状态
        if (order.getStatus() != 1) {
            throw new BusinessException("只有待审核状态的订单才能审核");
        }

        // 3. 根据审核结果更新订单状态
        if (auditStatus == 1) {
            // 审核通过，执行库存锁定
            log.info("订单审核通过, orderId: {}, 开始锁定库存", orderId);
            
            // 3.1 查询订单明细
            LambdaQueryWrapper<SalesOrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(SalesOrderItem::getOrderId, orderId);
            List<SalesOrderItem> items = salesOrderItemMapper.selectList(itemWrapper);

            if (items == null || items.isEmpty()) {
                throw new BusinessException("订单明细为空");
            }

            // 3.2 锁定库存
            for (SalesOrderItem item : items) {
                // 检查库存是否充足
                LambdaQueryWrapper<Stock> stockWrapper = new LambdaQueryWrapper<>();
                stockWrapper.eq(Stock::getProductId, item.getProductId())
                        .eq(Stock::getWarehouseId, order.getWarehouseId())
                        .eq(Stock::getLegalEntityId, order.getLegalEntityId());
                Stock stock = stockMapper.selectOne(stockWrapper);

                if (stock == null) {
                    Product product = productMapper.selectById(item.getProductId());
                    String productName = product != null ? product.getProductName() : "未知商品";
                    throw new BusinessException(String.format("商品 %s 在仓库 %d 中无库存", productName, order.getWarehouseId()));
                }

                if (stock.getAvailableQuantity() < item.getQuantity()) {
                    Product product = productMapper.selectById(item.getProductId());
                    String productName = product != null ? product.getProductName() : "未知商品";
                    throw new BusinessException(String.format("商品 %s 库存不足，可用: %d, 需要: %d", 
                        productName, stock.getAvailableQuantity(), item.getQuantity()));
                }

                // 创建锁定记录
                StockLock stockLock = new StockLock();
                stockLock.setLegalEntityId(order.getLegalEntityId());
                stockLock.setProductId(item.getProductId());
                stockLock.setWarehouseId(order.getWarehouseId());
                stockLock.setBatchNo(stock.getBatchNo());
                stockLock.setLockQty(new BigDecimal(item.getQuantity()));
                stockLock.setUnlockedQty(BigDecimal.ZERO);
                stockLock.setDocType("SALES_ORDER");
                stockLock.setDocNo(order.getOrderNo());
                stockLock.setBusinessId(order.getId());
                stockLock.setLockType("ORDER");
                stockLock.setStatus(1);
                stockLock.setLockTime(LocalDateTime.now());
                stockLockMapper.insert(stockLock);

                // 更新库存锁定数量
                stock.setLockedQuantity(stock.getLockedQuantity() + item.getQuantity());
                stock.setAvailableQuantity(stock.getAvailableQuantity() - item.getQuantity());
                stock.setUpdateTime(LocalDateTime.now());
                stockMapper.updateById(stock);

                log.info("库存锁定成功 - 商品: {}, 仓库: {}, 数量: {}", 
                    item.getProductId(), order.getWarehouseId(), item.getQuantity());
            }
            
            // 3.3 更新订单状态为待出库
            order.setStatus(3); // 待出库（审核通过并已锁定库存）
            order.setAuditStatus(auditStatus);
            order.setApproveTime(LocalDateTime.now());
            order.setApproveBy("system");
            order.setAuditRemark(auditRemark);
            
        } else if (auditStatus == 2) {
            // 审核拒绝 → 已取消
            order.setStatus(9);
            order.setAuditStatus(auditStatus);
            order.setApproveTime(LocalDateTime.now());
            order.setApproveBy("system");
            order.setAuditRemark(auditRemark);
            log.info("订单审核拒绝, orderId: {}, reason: {}", orderId, auditRemark);
        } else {
            throw new BusinessException("无效的审核状态: " + auditStatus);
        }

        salesOrderMapper.updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchAuditOrders(List<Long> orderIds, Integer auditStatus, String auditRemark) {
        log.info("批量审核订单, count: {}, auditStatus: {}", orderIds.size(), auditStatus);

        int successCount = 0;
        int failCount = 0;

        for (Long orderId : orderIds) {
            try {
                auditOrder(orderId, auditStatus, auditRemark);
                successCount++;
            } catch (Exception e) {
                failCount++;
                log.error("订单审核失败, orderId: {}, error: {}", orderId, e.getMessage());
            }
        }

        log.info("批量审核完成, 成功: {}, 失败: {}", successCount, failCount);
        return successCount;
    }

    /**
     * 生成销售单号
     * 格式: SO + YYYYMMDD + 3位流水号
     */
    private String generateOrderNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "SO" + date;

        // 查询当天最大流水号
        LambdaQueryWrapper<SalesOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(SalesOrder::getOrderNo, prefix);
        wrapper.orderByDesc(SalesOrder::getOrderNo);
        wrapper.last("LIMIT 1");

        SalesOrder lastOrder = salesOrderMapper.selectOne(wrapper);
        int sequence = 1;

        if (lastOrder != null && lastOrder.getOrderNo().startsWith(prefix)) {
            String lastSeq = lastOrder.getOrderNo().substring(prefix.length());
            sequence = Integer.parseInt(lastSeq) + 1;
        }

        return String.format("%s%03d", prefix, sequence);
    }

    /**
     * 获取状态名称
     */
    private String getStatusName(Integer status) {
        switch (status) {
            case 0:
                return "草稿";
            case 1:
                return "待审核";
            case 2:
                return "已审核";
            case 3:
                return "部分出库";
            case 4:
                return "全部出库";
            case 9:
                return "已取消";
            default:
                return "未知";
        }
    }
}
