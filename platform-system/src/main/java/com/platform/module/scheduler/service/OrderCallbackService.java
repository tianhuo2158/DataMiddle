package com.platform.module.scheduler.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.platform.module.event.dto.OrderStatusEvent;
import com.platform.module.event.publisher.EventPublisher;
import com.platform.module.scheduler.dto.OrderCallbackRequest;
import com.platform.module.sales.entity.SalesOrder;
import com.platform.module.sales.entity.SalesOrderItem;
import com.platform.module.sales.mapper.SalesOrderItemMapper;
import com.platform.module.sales.mapper.SalesOrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单回调服务
 * 
 * @author platform
 * @since 2026-01-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderCallbackService {
    
    private final SalesOrderMapper salesOrderMapper;
    private final SalesOrderItemMapper salesOrderItemMapper;
    
    @Autowired(required = false)
    private EventPublisher eventPublisher;
    
    /**
     * 处理订单状态回调
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleOrderCallback(OrderCallbackRequest request) {
        try {
            // 1. 查询订单
            SalesOrder order = salesOrderMapper.selectOne(
                    new LambdaQueryWrapper<SalesOrder>()
                            .eq(SalesOrder::getOrderNo, request.getOrderNo())
            );
            
            if (order == null) {
                log.error("订单不存在: orderNo={}", request.getOrderNo());
                throw new RuntimeException("订单不存在: " + request.getOrderNo());
            }
            
            Integer oldStatus = order.getStatus();
            
            // 2. 根据回调类型和状态更新订单
            updateOrderStatus(order, request);
            
            // 3. 如果是WMS拣货完成,更新明细实际数量
            if ("WMS".equals(request.getCallbackType()) && "PICKED".equals(request.getOrderStatus())) {
                updateOrderDetails(order.getId(), request.getDetails());
            }
            
            // 4. 更新订单
            salesOrderMapper.updateById(order);
            
            // 5. 发布订单状态变更事件
            if (eventPublisher != null) {
                OrderStatusEvent event = OrderStatusEvent.builder()
                        .orderNo(order.getOrderNo())
                        .orderType("SALES")
                        .oldStatus(oldStatus != null ? oldStatus.toString() : null)
                        .newStatus(order.getStatus() != null ? order.getStatus().toString() : null)
                        .callbackType(request.getCallbackType())
                        .externalOrderNo(request.getExternalOrderNo())
                        .trackingNo(request.getTrackingNo())
                        .remark(request.getRemark())
                        .eventTime(LocalDateTime.now())
                        .build();
                
                eventPublisher.publishOrderStatusEvent(event);
            }
            
            log.info("订单状态回调处理成功: orderNo={}, status={}->{}", 
                    request.getOrderNo(), oldStatus, order.getStatus());
            
        } catch (Exception e) {
            log.error("订单状态回调处理失败: {}", request, e);
            throw new RuntimeException("订单状态回调处理失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 更新订单状态
     */
    private void updateOrderStatus(SalesOrder order, OrderCallbackRequest request) {
        // 映射外部状态到内部状态
        Integer newStatus = mapExternalStatus(request.getOrderStatus());
        order.setStatus(newStatus);
        
        // 更新物流信息
        if (request.getLogisticsCode() != null) {
            order.setLogisticsCode(request.getLogisticsCode());
        }
        if (request.getLogisticsName() != null) {
            order.setLogisticsName(request.getLogisticsName());
        }
        if (request.getTrackingNo() != null) {
            order.setTrackingNo(request.getTrackingNo());
        }
        
        // 更新时间
        if (request.getShippedTime() != null) {
            order.setShippedTime(request.getShippedTime());
        }
        if (request.getDeliveredTime() != null) {
            order.setDeliveredTime(request.getDeliveredTime());
        }
        
        // 更新取消原因
        if (request.getCancelReason() != null) {
            order.setRemark(request.getCancelReason());
        }
        
        order.setUpdateTime(LocalDateTime.now());
    }
    
    /**
     * 映射外部状态到内部状态
     * 状态码说明：0-草稿 1-待审核 2-已审核 3-部分出库 4-全部出库 9-已取消
     */
    private Integer mapExternalStatus(String externalStatus) {
        return switch (externalStatus) {
            case "CONFIRMED" -> 2;      // 已确认 -> 已审核
            case "PICKING" -> 2;        // 拣货中 -> 已审核
            case "PICKED" -> 2;         // 已拣货 -> 已审核
            case "PACKING" -> 3;        // 打包中 -> 部分出库
            case "PACKED" -> 3;         // 已打包 -> 部分出库
            case "SHIPPED" -> 4;        // 已发货 -> 全部出库
            case "DELIVERED" -> 4;      // 已签收 -> 全部出库
            case "CANCELLED" -> 9;      // 已取消
            default -> 2;               // 默认为已审核
        };
    }
    
    /**
     * 更新订单明细实际数量（WMS拣货完成后回调）
     */
    private void updateOrderDetails(Long orderId, List<OrderCallbackRequest.OrderDetailCallback> details) {
        if (details == null || details.isEmpty()) {
            return;
        }
        
        for (OrderCallbackRequest.OrderDetailCallback detail : details) {
            salesOrderItemMapper.update(null,
                    new LambdaUpdateWrapper<SalesOrderItem>()
                            .eq(SalesOrderItem::getOrderId, orderId)
                            .eq(SalesOrderItem::getProductCode, detail.getProductCode())
                            .set(SalesOrderItem::getActualQuantity, detail.getActualQuantity())
                            .set(detail.getBatchNo() != null, SalesOrderItem::getBatchNo, detail.getBatchNo())
                            .set(SalesOrderItem::getUpdateTime, LocalDateTime.now())
            );
            
            log.info("更新订单明细实际数量: orderId={}, productCode={}, actualQty={}", 
                    orderId, detail.getProductCode(), detail.getActualQuantity());
        }
    }
}
