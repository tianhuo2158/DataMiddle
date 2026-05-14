package com.platform.module.sales.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.sales.entity.SalesOrder;
import com.platform.module.sales.entity.SalesOrderItem;
import com.platform.module.sales.entity.SalesOutboundItem;
import com.platform.module.sales.entity.SalesOutboundOrder;
import com.platform.module.sales.mapper.SalesOrderItemMapper;
import com.platform.module.sales.mapper.SalesOrderMapper;
import com.platform.module.sales.mapper.SalesOutboundItemMapper;
import com.platform.module.sales.mapper.SalesOutboundOrderMapper;
import com.platform.module.sales.service.SalesOutboundService;
import com.platform.module.inventory.service.InventoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 销售出库单Service实现类
 * 
 * @author AI Assistant
 * @date 2026-02-10
 */
@Slf4j
@Service
public class SalesOutboundServiceImpl extends ServiceImpl<SalesOutboundOrderMapper, SalesOutboundOrder> 
    implements SalesOutboundService {
    
    @Autowired
    private SalesOutboundOrderMapper outboundMapper;
    
    @Autowired
    private SalesOutboundItemMapper outboundItemMapper;
    
    @Autowired
    private SalesOrderMapper orderMapper;
    
    @Autowired
    private SalesOrderItemMapper orderItemMapper;
    
    @Lazy
    @Autowired
    private InventoryService inventoryService;
    
    /**
     * 创建出库单（基于订单）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOutbound(Long orderId) {
        log.info("Create outbound order for orderId: {}", orderId);
        
        // 1. 查询订单信息
        SalesOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("Order not found: " + orderId);
        }
        
        // 2. 检查订单状态（必须是已审核）
        if (order.getAuditStatus() == null || order.getAuditStatus() != 1) {
            throw new RuntimeException("Order must be audited before creating outbound");
        }
        
        // 3. 生成出库单号
        String outboundNo = generateOutboundNo();
        
        // 4. 创建出库单主记录
        SalesOutboundOrder outbound = new SalesOutboundOrder();
        outbound.setOutboundNo(outboundNo);
        outbound.setOrderId(orderId);
        outbound.setOrderNo(order.getOrderNo());
        outbound.setWarehouseId(order.getWarehouseId());
        outbound.setWarehouseName("Warehouse-" + order.getWarehouseId()); // 冗余字段
        outbound.setOutboundType(1); // 销售出库
        outbound.setStatus("PENDING"); // 待审核
        outbound.setCreateBy("system");
        
        outboundMapper.insert(outbound);
        Long outboundId = outbound.getId();
        
        // 5. 查询订单明细
        LambdaQueryWrapper<SalesOrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(SalesOrderItem::getOrderId, orderId);
        List<SalesOrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
        
        if (orderItems == null || orderItems.isEmpty()) {
            throw new RuntimeException("Order items not found for orderId: " + orderId);
        }
        
        // 6. 复制明细到出库单明细
        int totalQuantity = 0;
        for (SalesOrderItem orderItem : orderItems) {
            SalesOutboundItem outboundItem = new SalesOutboundItem();
            outboundItem.setOutboundId(outboundId);
            outboundItem.setProductId(orderItem.getProductId());
            outboundItem.setProductCode(orderItem.getProductCode());
            outboundItem.setProductName(orderItem.getProductName());
            outboundItem.setSpecification("Standard"); // 默认规格
            outboundItem.setUnit("PCS"); // 默认单位
            outboundItem.setQuantity(orderItem.getQuantity());
            outboundItem.setBatchNo(orderItem.getBatchNo());
            
            outboundItemMapper.insert(outboundItem);
            totalQuantity += orderItem.getQuantity();
        }
        
        // 7. 更新出库单总数量
        outbound.setTotalQuantity(totalQuantity);
        outboundMapper.updateById(outbound);
        
        log.info("Outbound order created successfully: {}, totalQuantity: {}", outboundNo, totalQuantity);
        return outboundId;
    }
    
    /**
     * 审核出库单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditOutbound(Long id, Boolean approved, String auditUser) {
        log.info("Audit outbound order: id={}, approved={}, auditUser={}", id, approved, auditUser);
        
        // 1. 查询出库单
        SalesOutboundOrder outbound = outboundMapper.selectById(id);
        if (outbound == null) {
            throw new RuntimeException("Outbound order not found: " + id);
        }
        
        // 2. 检查状态（必须是PENDING）
        if (!"PENDING".equals(outbound.getStatus())) {
            throw new RuntimeException("Outbound order status must be PENDING, current: " + outbound.getStatus());
        }
        
        // 3. 如果审核通过，检查库存是否充足
        if (approved) {
            LambdaQueryWrapper<SalesOutboundItem> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SalesOutboundItem::getOutboundId, id);
            List<SalesOutboundItem> items = outboundItemMapper.selectList(wrapper);
            
            for (SalesOutboundItem item : items) {
                // 查询库存是否充足
                log.info("Check stock for productId: {}, warehouseId: {}, quantity: {}", 
                    item.getProductId(), outbound.getWarehouseId(), item.getQuantity());
                
                // 查询可用库存
                Integer availableStock = inventoryService.queryStock(
                    outbound.getWarehouseId(), 
                    item.getProductId(), 
                    1L // 默认法人主体ID
                );
                
                if (availableStock == null || availableStock < item.getQuantity()) {
                    throw new RuntimeException(String.format(
                        "Insufficient stock: productId=%d, required=%d, available=%d",
                        item.getProductId(), item.getQuantity(), availableStock == null ? 0 : availableStock
                    ));
                }
            }
            
            outbound.setStatus("AUDITED");
        } else {
            outbound.setStatus("CANCELLED");
        }
        
        outbound.setAuditUser(auditUser);
        outbound.setAuditTime(LocalDateTime.now());
        outboundMapper.updateById(outbound);
        
        log.info("Outbound order audited: {}, status: {}", id, outbound.getStatus());
    }
    
    /**
     * 确认出库（扣减库存）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOutbound(Long id, String outboundUser) {
        log.info("Confirm outbound: id={}, outboundUser={}", id, outboundUser);
        
        // 1. 查询出库单
        SalesOutboundOrder outbound = outboundMapper.selectById(id);
        if (outbound == null) {
            throw new RuntimeException("Outbound order not found: " + id);
        }
        
        // 2. 检查状态（必须是AUDITED）
        if (!"AUDITED".equals(outbound.getStatus())) {
            throw new RuntimeException("Outbound order status must be AUDITED, current: " + outbound.getStatus());
        }
        
        // 3. 查询出库单明细
        LambdaQueryWrapper<SalesOutboundItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SalesOutboundItem::getOutboundId, id);
        List<SalesOutboundItem> items = outboundItemMapper.selectList(wrapper);
        
        // 4. 扣减库存
        for (SalesOutboundItem item : items) {
            log.info("Reduce stock: productId={}, warehouseId={}, quantity={}", 
                item.getProductId(), outbound.getWarehouseId(), item.getQuantity());
            
            // 调用库存服务扣减库存
            try {
                // 使用InventoryService的decreaseStock方法：(仓库ID, 商品ID, 数量, 法人主体ID, 备注)
                inventoryService.decreaseStock(
                    outbound.getWarehouseId(), 
                    item.getProductId(), 
                    item.getQuantity(), 
                    1L, // 默认法人主体ID（实际应从订单获取）
                    "销售出库：" + outbound.getOutboundNo()
                );
            } catch (Exception e) {
                log.error("Reduce stock failed: {}", e.getMessage());
                throw new RuntimeException("Reduce stock failed: " + e.getMessage());
            }
        }
        
        // 5. 更新出库单状态
        outbound.setStatus("COMPLETED");
        outbound.setOutboundUser(outboundUser);
        outbound.setOutboundTime(LocalDateTime.now());
        outboundMapper.updateById(outbound);
        
        log.info("Outbound confirmed successfully: {}", id);
    }
    
    /**
     * 取消出库单
     */
    @Override
    public void cancelOutbound(Long id) {
        log.info("Cancel outbound order: {}", id);
        
        SalesOutboundOrder outbound = outboundMapper.selectById(id);
        if (outbound == null) {
            throw new RuntimeException("Outbound order not found: " + id);
        }
        
        // 只有PENDING和AUDITED状态可以取消
        if ("COMPLETED".equals(outbound.getStatus())) {
            throw new RuntimeException("Cannot cancel completed outbound order");
        }
        
        outbound.setStatus("CANCELLED");
        outboundMapper.updateById(outbound);
        
        log.info("Outbound order cancelled: {}", id);
    }
    
    /**
     * 根据订单ID查询出库单
     */
    @Override
    public List<SalesOutboundOrder> getByOrderId(Long orderId) {
        LambdaQueryWrapper<SalesOutboundOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SalesOutboundOrder::getOrderId, orderId);
        wrapper.orderByDesc(SalesOutboundOrder::getCreateTime);
        return outboundMapper.selectList(wrapper);
    }
    
    /**
     * 获取出库单详情（含明细）
     */
    @Override
    public Map<String, Object> getDetailById(Long id) {
        SalesOutboundOrder outbound = outboundMapper.selectById(id);
        if (outbound == null) {
            throw new RuntimeException("Outbound order not found: " + id);
        }
        
        LambdaQueryWrapper<SalesOutboundItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SalesOutboundItem::getOutboundId, id);
        List<SalesOutboundItem> items = outboundItemMapper.selectList(wrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("outbound", outbound);
        result.put("items", items);
        
        return result;
    }
    
    /**
     * 出库统计（按状态分组）
     */
    @Override
    public Map<String, Long> getStatistics() {
        List<SalesOutboundOrder> all = outboundMapper.selectList(null);
        
        Map<String, Long> stats = all.stream()
            .collect(Collectors.groupingBy(
                SalesOutboundOrder::getStatus,
                Collectors.counting()
            ));
        
        // 确保所有状态都有值
        stats.putIfAbsent("PENDING", 0L);
        stats.putIfAbsent("AUDITED", 0L);
        stats.putIfAbsent("COMPLETED", 0L);
        stats.putIfAbsent("CANCELLED", 0L);
        stats.put("TOTAL", (long) all.size());
        
        return stats;
    }
    
    /**
     * 生成出库单号
     * 格式: OUT + yyyyMMdd + 4位流水号
     */
    private String generateOutboundNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "OUT" + dateStr;
        
        // 查询今天已有的最大流水号
        LambdaQueryWrapper<SalesOutboundOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(SalesOutboundOrder::getOutboundNo, prefix);
        wrapper.orderByDesc(SalesOutboundOrder::getOutboundNo);
        wrapper.last("LIMIT 1");
        
        SalesOutboundOrder latest = outboundMapper.selectOne(wrapper);
        
        int sequence = 1;
        if (latest != null) {
            String lastNo = latest.getOutboundNo();
            String seqStr = lastNo.substring(prefix.length());
            sequence = Integer.parseInt(seqStr) + 1;
        }
        
        return prefix + String.format("%04d", sequence);
    }
}
