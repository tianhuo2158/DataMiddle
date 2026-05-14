package com.platform.module.oms.service;

import com.platform.module.oms.dto.OrderPushResult;
import com.platform.module.oms.dto.OrderRoutingResult;
import com.platform.module.oms.entity.OmsOrder;
import com.platform.module.oms.enums.OmsOrderStatus;
import com.platform.module.oms.service.push.IOrderPushService;
import com.platform.module.oms.service.routing.IOrderRoutingService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * OMS订单编排服务
 * 负责完整的订单流程编排：路由 -> 推送 -> 完成
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OmsOrderOrchestrationService {
    
    private final IOmsOrderService omsOrderService;
    private final IOrderRoutingService orderRoutingService;
    private final IOrderPushService orderPushService;
    private final OmsOrderStatusService orderStatusService;
    
    /**
     * 处理完整的订单流程
     * 
     * @param orderId 订单ID
     * @return 处理结果
     */
    @Transactional(rollbackFor = Exception.class)
    public OmsOrderProcessResult processOrderFullFlow(Long orderId) {
        log.info("开始处理订单完整流程, orderId: {}", orderId);
        
        OmsOrderProcessResult result = new OmsOrderProcessResult();
        result.setOrderId(orderId);
        result.setSuccess(false);
        
        try {
            // 1. 查询订单
            OmsOrder order = omsOrderService.getById(orderId);
            if (order == null) {
                result.setErrorMessage("订单不存在");
                return result;
            }
            
            result.setOmsOrderNo(order.getOmsOrderNo());
            
            // 2. 检查订单状态
            OmsOrderStatus currentStatus = OmsOrderStatus.fromCode(order.getOrderStatus());
            if (currentStatus == null) {
                result.setErrorMessage("订单状态无效");
                return result;
            }
            
            // 如果订单已完成或已取消，直接返回
            if (currentStatus == OmsOrderStatus.COMPLETED || currentStatus == OmsOrderStatus.CANCELLED) {
                result.setSuccess(true);
                result.setCurrentStatus(currentStatus.getName());
                result.setMessage("订单已完成或已取消，无需处理");
                return result;
            }
            
            // 3. 执行路由（如果是待路由状态）
            if (currentStatus == OmsOrderStatus.PENDING_ROUTING || currentStatus == OmsOrderStatus.EXCEPTION) {
                log.info("执行订单路由, orderId: {}", orderId);
                
                OrderRoutingResult routingResult = orderRoutingService.routeOrder(orderId);
                result.setRoutingResult(routingResult);
                
                if (!routingResult.getSuccess()) {
                    orderStatusService.markAsException(orderId, "路由失败: " + routingResult.getErrorMessage());
                    result.setErrorMessage("订单路由失败: " + routingResult.getErrorMessage());
                    return result;
                }
                
                // 应用路由结果
                boolean applied = orderRoutingService.applyRoutingResult(orderId, routingResult);
                if (!applied) {
                    orderStatusService.markAsException(orderId, "路由结果应用失败");
                    result.setErrorMessage("路由结果应用失败");
                    return result;
                }
                
                log.info("订单路由成功, orderId: {}, warehouse: {}", orderId, routingResult.getWarehouseName());
            }
            
            // 4. 执行推送（如果是已路由状态）
            OmsOrderStatus statusAfterRouting = orderStatusService.getOrderStatus(orderId);
            if (statusAfterRouting == OmsOrderStatus.ROUTED) {
                log.info("执行订单推送, orderId: {}", orderId);
                
                OrderPushResult pushResult = orderPushService.pushOrderToPlatform(orderId);
                result.setPushResult(pushResult);
                
                if (!pushResult.getSuccess()) {
                    orderStatusService.markAsException(orderId, "推送失败: " + pushResult.getErrorMessage());
                    result.setErrorMessage("订单推送失败: " + pushResult.getErrorMessage());
                    return result;
                }
                
                log.info("订单推送成功, orderId: {}, salesOrderId: {}", orderId, pushResult.getPlatformOrderId());
                result.setSalesOrderId(pushResult.getPlatformOrderId());
            }
            
            // 5. 查询最终状态
            OmsOrderStatus finalStatus = orderStatusService.getOrderStatus(orderId);
            result.setCurrentStatus(finalStatus.getName());
            result.setSuccess(true);
            result.setMessage("订单处理成功");
            
            log.info("订单完整流程处理成功, orderId: {}, finalStatus: {}", orderId, finalStatus.getName());
            
        } catch (Exception e) {
            log.error("订单流程处理失败, orderId: " + orderId, e);
            result.setErrorMessage("处理异常: " + e.getMessage());
            
            // 标记订单为异常状态
            try {
                orderStatusService.markAsException(orderId, e.getMessage());
            } catch (Exception ex) {
                log.error("标记订单异常状态失败", ex);
            }
        }
        
        return result;
    }
    
    /**
     * 批量处理订单
     * 
     * @param orderIds 订单ID列表
     * @return 处理统计结果
     */
    public BatchProcessResult batchProcessOrders(java.util.List<Long> orderIds) {
        log.info("批量处理订单, 数量: {}", orderIds.size());
        
        BatchProcessResult result = new BatchProcessResult();
        result.setTotalCount(orderIds.size());
        
        int successCount = 0;
        int failCount = 0;
        
        for (Long orderId : orderIds) {
            try {
                OmsOrderProcessResult processResult = processOrderFullFlow(orderId);
                if (processResult.getSuccess()) {
                    successCount++;
                } else {
                    failCount++;
                }
            } catch (Exception e) {
                log.error("批量处理订单失败, orderId: " + orderId, e);
                failCount++;
            }
        }
        
        result.setSuccessCount(successCount);
        result.setFailCount(failCount);
        
        log.info("批量处理订单完成, 总数: {}, 成功: {}, 失败: {}", 
                orderIds.size(), successCount, failCount);
        
        return result;
    }
    
    /**
     * 订单处理结果
     */
    @Data
    public static class OmsOrderProcessResult {
        /**
         * 是否成功
         */
        private Boolean success;
        
        /**
         * 订单ID
         */
        private Long orderId;
        
        /**
         * OMS订单号
         */
        private String omsOrderNo;
        
        /**
         * 当前状态
         */
        private String currentStatus;
        
        /**
         * 路由结果
         */
        private OrderRoutingResult routingResult;
        
        /**
         * 推送结果
         */
        private OrderPushResult pushResult;
        
        /**
         * 销售订单ID
         */
        private Long salesOrderId;
        
        /**
         * 消息
         */
        private String message;
        
        /**
         * 错误信息
         */
        private String errorMessage;
    }
    
    /**
     * 批量处理结果
     */
    @Data
    public static class BatchProcessResult {
        /**
         * 总数
         */
        private Integer totalCount;
        
        /**
         * 成功数
         */
        private Integer successCount;
        
        /**
         * 失败数
         */
        private Integer failCount;
    }
}
