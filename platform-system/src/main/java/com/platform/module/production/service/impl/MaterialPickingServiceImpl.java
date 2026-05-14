package com.platform.module.production.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.exception.BusinessException;
import com.platform.module.production.dto.MaterialPickingRequest;
import com.platform.module.production.entity.*;
import com.platform.module.production.mapper.*;
import com.platform.module.production.service.MaterialPickingService;
import com.platform.module.production.vo.MaterialPickingVO;
import com.platform.module.inventory.entity.Inventory;
import com.platform.module.inventory.mapper.InventoryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 生产领料服务实现类
 *
 * @author platform
 * @since 2026-01-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialPickingServiceImpl implements MaterialPickingService {

    private final MaterialPickingMapper pickingMapper;
    private final MaterialPickingItemMapper pickingItemMapper;
    private final ProductionOrderMapper orderMapper;
    private final ProductionOrderItemMapper orderItemMapper;
    private final InventoryMapper inventoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createPickingByOrder(Long orderId, Long warehouseId, String picker) {
        log.info("开始创建领料单: orderId={}, warehouseId={}, picker={}", orderId, warehouseId, picker);

        // 1. 查询生产工单
        ProductionOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("生产工单不存在");
        }
        
        // 2. 检查工单状态(只有待生产或生产中可以领料)
        if (order.getStatus() != 2 && order.getStatus() != 3) {
            throw new BusinessException("工单状态不允许领料,当前状态: " + order.getStatus());
        }

        // 3. 查询工单BOM明细
        LambdaQueryWrapper<ProductionOrderItem> itemQuery = new LambdaQueryWrapper<>();
        itemQuery.eq(ProductionOrderItem::getOrderId, orderId);
        List<ProductionOrderItem> orderItems = orderItemMapper.selectList(itemQuery);
        
        if (orderItems.isEmpty()) {
            throw new BusinessException("工单BOM明细为空");
        }

        // 4. 生成领料单号
        String pickingNo = generatePickingNo();

        // 5. 创建领料单主表
        MaterialPicking picking = new MaterialPicking();
        picking.setPickingNo(pickingNo);
        picking.setOrderId(orderId);
        picking.setOrderNo(order.getOrderNo());
        picking.setWarehouseId(warehouseId);
        picking.setWarehouseName(order.getWarehouseName());
        picking.setLegalEntityId(order.getLegalEntityId());
        picking.setStatus(1); // 待审核
        picking.setPicker(picker);
        picking.setCreateTime(LocalDateTime.now());
        picking.setUpdateTime(LocalDateTime.now());
        pickingMapper.insert(picking);

        // 6. 创建领料明细
        for (ProductionOrderItem orderItem : orderItems) {
            MaterialPickingItem pickingItem = new MaterialPickingItem();
            pickingItem.setPickingId(picking.getId());
            pickingItem.setPickingNo(pickingNo);
            pickingItem.setOrderItemId(orderItem.getId());
            pickingItem.setMaterialId(orderItem.getMaterialId());
            pickingItem.setMaterialCode(orderItem.getMaterialCode());
            pickingItem.setMaterialName(orderItem.getMaterialName());
            pickingItem.setRequiredQty(orderItem.getRequiredQty());
            pickingItem.setActualQty(orderItem.getRequiredQty()); // 默认实际数量=需求数量
            pickingItem.setUnit(orderItem.getUnit());
            // 批次号由出库时根据先进先出原则自动选择
            pickingItem.setCreateTime(LocalDateTime.now());
            pickingItem.setUpdateTime(LocalDateTime.now());
            pickingItemMapper.insert(pickingItem);
        }

        log.info("领料单创建成功: pickingNo={}", pickingNo);
        return pickingNo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createPicking(MaterialPickingRequest request) {
        log.info("开始创建领料单(手动): request={}", request);

        // 1. 校验工单
        ProductionOrder order = orderMapper.selectById(request.getOrderId());
        if (order == null) {
            throw new BusinessException("生产工单不存在");
        }

        // 2. 生成领料单号
        String pickingNo = generatePickingNo();

        // 3. 创建领料单主表
        MaterialPicking picking = new MaterialPicking();
        picking.setPickingNo(pickingNo);
        picking.setOrderId(request.getOrderId());
        picking.setOrderNo(request.getOrderNo());
        picking.setWarehouseId(request.getWarehouseId());
        picking.setLegalEntityId(request.getLegalEntityId());
        picking.setStatus(1); // 待审核
        picking.setPicker(request.getPicker());
        picking.setRemark(request.getRemark());
        picking.setCreateTime(LocalDateTime.now());
        picking.setUpdateTime(LocalDateTime.now());
        pickingMapper.insert(picking);

        // 4. 创建领料明细
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            for (MaterialPickingRequest.MaterialPickingItemDTO itemDTO : request.getItems()) {
                MaterialPickingItem pickingItem = new MaterialPickingItem();
                pickingItem.setPickingId(picking.getId());
                pickingItem.setPickingNo(pickingNo);
                pickingItem.setOrderItemId(itemDTO.getOrderItemId());
                pickingItem.setMaterialId(itemDTO.getMaterialId());
                pickingItem.setMaterialCode(itemDTO.getMaterialCode());
                pickingItem.setRequiredQty(itemDTO.getRequiredQty());
                pickingItem.setActualQty(itemDTO.getActualQty());
                pickingItem.setBatchNo(itemDTO.getBatchNo());
                pickingItem.setRemark(itemDTO.getRemark());
                pickingItem.setCreateTime(LocalDateTime.now());
                pickingItem.setUpdateTime(LocalDateTime.now());
                pickingItemMapper.insert(pickingItem);
            }
        }

        log.info("领料单创建成功(手动): pickingNo={}", pickingNo);
        return pickingNo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean auditPicking(String pickingNo, String auditor) {
        log.info("开始审核领料单: pickingNo={}, auditor={}", pickingNo, auditor);

        // 1. 查询领料单
        LambdaQueryWrapper<MaterialPicking> query = new LambdaQueryWrapper<>();
        query.eq(MaterialPicking::getPickingNo, pickingNo);
        MaterialPicking picking = pickingMapper.selectOne(query);
        
        if (picking == null) {
            throw new BusinessException("领料单不存在");
        }
        
        if (picking.getStatus() != 1) {
            throw new BusinessException("领料单状态不允许审核");
        }

        // 2. 检查库存是否充足
        LambdaQueryWrapper<MaterialPickingItem> itemQuery = new LambdaQueryWrapper<>();
        itemQuery.eq(MaterialPickingItem::getPickingId, picking.getId());
        List<MaterialPickingItem> items = pickingItemMapper.selectList(itemQuery);
        
        for (MaterialPickingItem item : items) {
            BigDecimal availableQty = getAvailableInventory(picking.getWarehouseId(), item.getMaterialId());
            if (availableQty.compareTo(item.getActualQty()) < 0) {
                throw new BusinessException(String.format("物料[%s]库存不足,需求:%s,可用:%s", 
                    item.getMaterialName(), item.getActualQty(), availableQty));
            }
        }

        // 3. 更新领料单状态
        picking.setStatus(2); // 已审核
        picking.setAuditor(auditor);
        picking.setAuditTime(LocalDateTime.now());
        picking.setUpdateTime(LocalDateTime.now());
        pickingMapper.updateById(picking);

        log.info("领料单审核成功: pickingNo={}", pickingNo);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean executeOutbound(String pickingNo, String operator) {
        log.info("开始执行出库: pickingNo={}, operator={}", pickingNo, operator);

        // 1. 查询领料单
        LambdaQueryWrapper<MaterialPicking> query = new LambdaQueryWrapper<>();
        query.eq(MaterialPicking::getPickingNo, pickingNo);
        MaterialPicking picking = pickingMapper.selectOne(query);
        
        if (picking == null) {
            throw new BusinessException("领料单不存在");
        }
        
        if (picking.getStatus() != 2) {
            throw new BusinessException("领料单未审核,不能出库");
        }

        // 2. 查询领料明细
        LambdaQueryWrapper<MaterialPickingItem> itemQuery = new LambdaQueryWrapper<>();
        itemQuery.eq(MaterialPickingItem::getPickingId, picking.getId());
        List<MaterialPickingItem> items = pickingItemMapper.selectList(itemQuery);

        // 3. 逐个物料扣减库存
        for (MaterialPickingItem item : items) {
            // 3.1 查询可用库存(按批次,先进先出)
            List<Inventory> inventories = findAvailableInventories(
                picking.getWarehouseId(), 
                item.getMaterialId(), 
                item.getActualQty()
            );
            
            // 3.2 扣减库存
            BigDecimal remainQty = item.getActualQty();
            StringBuilder batchNos = new StringBuilder();
            
            for (Inventory inv : inventories) {
                if (remainQty.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }
                
                BigDecimal deductQty = remainQty.min(inv.getQuantity());
                inv.setQuantity(inv.getQuantity().subtract(deductQty));
                inv.setUpdateTime(LocalDateTime.now());
                inventoryMapper.updateById(inv);
                
                remainQty = remainQty.subtract(deductQty);
                
                if (batchNos.length() > 0) {
                    batchNos.append(",");
                }
                batchNos.append(inv.getBatchNo());
                
                log.info("扣减库存: 物料={}, 批次={}, 数量={}", item.getMaterialName(), inv.getBatchNo(), deductQty);
            }
            
            // 3.3 更新领料明细的批次号
            if (batchNos.length() > 0) {
                item.setBatchNo(batchNos.toString());
                item.setUpdateTime(LocalDateTime.now());
                pickingItemMapper.updateById(item);
            }
        }

        // 4. 更新领料单状态
        picking.setStatus(3); // 已出库
        picking.setOutboundPerson(operator);
        picking.setOutboundTime(LocalDateTime.now());
        picking.setUpdateTime(LocalDateTime.now());
        pickingMapper.updateById(picking);

        log.info("领料出库成功: pickingNo={}", pickingNo);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelPicking(String pickingNo, String operator) {
        log.info("开始取消领料单: pickingNo={}, operator={}", pickingNo, operator);

        LambdaQueryWrapper<MaterialPicking> query = new LambdaQueryWrapper<>();
        query.eq(MaterialPicking::getPickingNo, pickingNo);
        MaterialPicking picking = pickingMapper.selectOne(query);
        
        if (picking == null) {
            throw new BusinessException("领料单不存在");
        }
        
        if (picking.getStatus() == 3) {
            throw new BusinessException("领料单已出库,不能取消");
        }

        picking.setStatus(4); // 已取消
        picking.setUpdateTime(LocalDateTime.now());
        pickingMapper.updateById(picking);

        log.info("领料单取消成功: pickingNo={}", pickingNo);
        return true;
    }

    @Override
    public MaterialPicking getPickingDetail(String pickingNo) {
        LambdaQueryWrapper<MaterialPicking> query = new LambdaQueryWrapper<>();
        query.eq(MaterialPicking::getPickingNo, pickingNo);
        return pickingMapper.selectOne(query);
    }

    public Page<MaterialPicking> listPicking(Page<MaterialPicking> page, String orderNo, Integer status) {
        LambdaQueryWrapper<MaterialPicking> query = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(orderNo)) {
            query.eq(MaterialPicking::getOrderNo, orderNo);
        }
        
        if (status != null) {
            query.eq(MaterialPicking::getStatus, status);
        }
        
        query.orderByDesc(MaterialPicking::getCreateTime);
        
        return pickingMapper.selectPage(page, query);
    }

    @Override
    public MaterialPickingVO getPickingDetailFull(String pickingNo) {
        MaterialPicking picking = getPickingDetail(pickingNo);
        if (picking == null) {
            throw new com.platform.common.exception.BusinessException("领料单不存在: " + pickingNo);
        }
        MaterialPickingVO vo = BeanUtil.copyProperties(picking, MaterialPickingVO.class);
        // 查询明细
        LambdaQueryWrapper<MaterialPickingItem> itemQuery = new LambdaQueryWrapper<>();
        itemQuery.eq(MaterialPickingItem::getPickingId, picking.getId());
        List<MaterialPickingItem> items = pickingItemMapper.selectList(itemQuery);
        vo.setItems(items);
        return vo;
    }

    @Override
    public Page<MaterialPickingVO> listPickingVO(Page<MaterialPicking> page, String orderNo, Integer status) {
        Page<MaterialPicking> pickingPage = listPicking(page, orderNo, status);
        Page<MaterialPickingVO> voPage = new Page<>(pickingPage.getCurrent(), pickingPage.getSize(), pickingPage.getTotal());
        List<MaterialPickingVO> voList = pickingPage.getRecords().stream().map(p -> {
            MaterialPickingVO vo = BeanUtil.copyProperties(p, MaterialPickingVO.class);
            return vo;
        }).collect(java.util.stream.Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    /**
     * 生成领料单号
     * 格式: LLD{yyyyMMdd}{流水号}
     */
    private String generatePickingNo() {
        String date = DateUtil.format(DateUtil.date(), "yyyyMMdd");
        String prefix = "LLD" + date;
        
        // 查询当天最大流水号
        LambdaQueryWrapper<MaterialPicking> query = new LambdaQueryWrapper<>();
        query.likeRight(MaterialPicking::getPickingNo, prefix);
        query.orderByDesc(MaterialPicking::getPickingNo);
        query.last("LIMIT 1");
        
        MaterialPicking lastPicking = pickingMapper.selectOne(query);
        
        int sequence = 1;
        if (lastPicking != null) {
            String lastNo = lastPicking.getPickingNo();
            String lastSeq = lastNo.substring(prefix.length());
            sequence = Integer.parseInt(lastSeq) + 1;
        }
        
        return prefix + String.format("%04d", sequence);
    }

    /**
     * 获取可用库存数量
     */
    private BigDecimal getAvailableInventory(Long warehouseId, Long materialId) {
        LambdaQueryWrapper<Inventory> query = new LambdaQueryWrapper<>();
        query.eq(Inventory::getWarehouseId, warehouseId);
        query.eq(Inventory::getProductId, materialId);
        
        List<Inventory> inventories = inventoryMapper.selectList(query);
        
        return inventories.stream()
            .map(Inventory::getQuantity)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 查找可用库存(先进先出)
     */
    private List<Inventory> findAvailableInventories(Long warehouseId, Long materialId, BigDecimal requiredQty) {
        LambdaQueryWrapper<Inventory> query = new LambdaQueryWrapper<>();
        query.eq(Inventory::getWarehouseId, warehouseId);
        query.eq(Inventory::getProductId, materialId);
        query.gt(Inventory::getQuantity, BigDecimal.ZERO);
        query.orderByAsc(Inventory::getCreateTime); // 先进先出
        
        List<Inventory> inventories = inventoryMapper.selectList(query);
        
        // 筛选出满足需求数量的库存
        List<Inventory> result = new ArrayList<>();
        BigDecimal accumulatedQty = BigDecimal.ZERO;
        
        for (Inventory inv : inventories) {
            result.add(inv);
            accumulatedQty = accumulatedQty.add(inv.getQuantity());
            
            if (accumulatedQty.compareTo(requiredQty) >= 0) {
                break;
            }
        }
        
        if (accumulatedQty.compareTo(requiredQty) < 0) {
            throw new BusinessException(String.format("库存不足,需求:%s,可用:%s", requiredQty, accumulatedQty));
        }
        
        return result;
    }
}
