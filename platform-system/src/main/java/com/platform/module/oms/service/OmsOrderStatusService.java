package com.platform.module.oms.service;

import com.platform.module.oms.entity.OmsOrder;
import com.platform.module.oms.enums.OmsOrderStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * OMS订单状态管理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OmsOrderStatusService {
    
    private final IOmsOrderService omsOrderService;
    
    /**
     * 更新订单状态
     * 
     * @param orderId 订单ID
     * @param targetStatus 目标状态
     * @param reason 状态变更原因
     * @return 是否更新成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrderStatus(Long orderId, OmsOrderStatus targetStatus, String reason) {
        if (orderId == null || targetStatus == null) {
            log.warn("参数无效: orderId={}, targetStatus={}", orderId, targetStatus);
            return false;
        }
        
        // 查询订单
        OmsOrder order = omsOrderService.getById(orderId);
        if (order == null) {
            log.warn("订单不存在: orderId={}", orderId);
            return false;
        }
        
        // 检查状态流转是否合法
        OmsOrderStatus currentStatus = OmsOrderStatus.fromCode(order.getOrderStatus());
        if (currentStatus == null) {
            log.warn("当前订单状态无效: orderId={}, status={}", orderId, order.getOrderStatus());
            return false;
        }
        
        if (!currentStatus.canTransitionTo(targetStatus)) {
            log.warn("订单状态流转不合法: orderId={}, from={}, to={}", 
                    orderId, currentStatus.getName(), targetStatus.getName());
            return false;
        }
        
        // 更新订单状态
        OmsOrder updateOrder = new OmsOrder();
        updateOrder.setId(orderId);
        updateOrder.setOrderStatus(targetStatus.getCode());
        updateOrder.setUpdateTime(LocalDateTime.now());
        
        // 根据状态添加额外信息
        if (targetStatus == OmsOrderStatus.EXCEPTION) {
            updateOrder.setPushError(reason);
        }
        
        boolean success = omsOrderService.updateById(updateOrder);
        
        if (success) {
            log.info("订单状态更新成功: orderId={}, from={}, to={}, reason={}", 
                    orderId, currentStatus.getName(), targetStatus.getName(), reason);
        } else {
            log.error("订单状态更新失败: orderId={}", orderId);
        }
        
        return success;
    }
    
    /**
     * 标记订单为待路由
     */
    public boolean markAsPendingRouting(Long orderId) {
        return updateOrderStatus(orderId, OmsOrderStatus.PENDING_ROUTING, "重置为待路由");
    }
    
    /**
     * 标记订单为已路由
     */
    public boolean markAsRouted(Long orderId, String routingReason) {
        return updateOrderStatus(orderId, OmsOrderStatus.ROUTED, routingReason);
    }
    
    /**
     * 标记订单为已推送
     */
    public boolean markAsPushed(Long orderId) {
        return updateOrderStatus(orderId, OmsOrderStatus.PUSHED, "订单已推送到数据中心");
    }
    
    /**
     * 标记订单为已完成
     */
    public boolean markAsCompleted(Long orderId) {
        return updateOrderStatus(orderId, OmsOrderStatus.COMPLETED, "订单已完成");
    }
    
    /**
     * 标记订单为异常
     */
    public boolean markAsException(Long orderId, String errorMessage) {
        return updateOrderStatus(orderId, OmsOrderStatus.EXCEPTION, errorMessage);
    }
    
    /**
     * 标记订单为已取消
     */
    public boolean markAsCancelled(Long orderId, String cancelReason) {
        return updateOrderStatus(orderId, OmsOrderStatus.CANCELLED, cancelReason);
    }
    
    /**
     * 获取订单当前状态
     */
    public OmsOrderStatus getOrderStatus(Long orderId) {
        OmsOrder order = omsOrderService.getById(orderId);
        if (order == null) {
            return null;
        }
        return OmsOrderStatus.fromCode(order.getOrderStatus());
    }
}
