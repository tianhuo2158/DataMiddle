package com.platform.module.oms.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.oms.dto.OrderPushResult;
import com.platform.module.oms.dto.OrderRoutingResult;
import com.platform.module.oms.entity.OmsOrder;
import com.platform.module.oms.service.IOmsOrderService;
import com.platform.module.oms.service.push.IOrderPushService;
import com.platform.module.oms.service.routing.IOrderRoutingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * OMS自动化定时任务
 * - 自动路由待路由订单
 * - 自动推送已路由订单
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OmsAutoTask {
    
    private final IOmsOrderService omsOrderService;
    private final IOrderRoutingService orderRoutingService;
    private final IOrderPushService orderPushService;
    
    /**
     * 自动路由待路由订单
     * 每3分钟执行一次
     */
    @Scheduled(cron = "0 */3 * * * ?")
    public void autoRouteOrders() {
        log.info("========== 开始自动路由待路由订单 ==========");
        
        try {
            // 查询待路由订单 (orderStatus = 1)
            LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OmsOrder::getOrderStatus, 1)
                    .eq(OmsOrder::getPayStatus, 2) // 只处理已支付订单
                    .orderByAsc(OmsOrder::getCreateTime)
                    .last("LIMIT 50"); // 每次最多处理50单
            
            List<OmsOrder> pendingOrders = omsOrderService.list(wrapper);
            
            if (pendingOrders.isEmpty()) {
                log.info("没有待路由订单");
                return;
            }
            
            log.info("发现{}条待路由订单，开始处理", pendingOrders.size());
            
            int successCount = 0;
            int failCount = 0;
            
            for (OmsOrder order : pendingOrders) {
                try {
                    // 执行路由
                    OrderRoutingResult result = orderRoutingService.routeOrder(order.getId());
                    
                    if (result.getSuccess()) {
                        // 应用路由结果
                        boolean applied = orderRoutingService.applyRoutingResult(order.getId(), result);
                        if (applied) {
                            successCount++;
                            log.info("订单路由成功: omsOrderNo={}, warehouse={}", 
                                    order.getOmsOrderNo(), result.getWarehouseName());
                        } else {
                            failCount++;
                            log.error("订单路由结果应用失败: omsOrderNo={}", order.getOmsOrderNo());
                        }
                    } else {
                        failCount++;
                        log.error("订单路由失败: omsOrderNo={}, reason={}", 
                                order.getOmsOrderNo(), result.getErrorMessage());
                    }
                    
                } catch (Exception e) {
                    failCount++;
                    log.error("订单路由异常: omsOrderNo=" + order.getOmsOrderNo(), e);
                }
            }
            
            log.info("自动路由完成: 成功={}, 失败={}", successCount, failCount);
            
        } catch (Exception e) {
            log.error("自动路由任务执行失败", e);
        }
        
        log.info("========== 自动路由任务结束 ==========");
    }
    
    /**
     * 自动推送已路由订单
     * 每5分钟执行一次
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void autoPushOrders() {
        log.info("========== 开始自动推送已路由订单 ==========");
        
        try {
            // 查询已路由但未推送的订单 (orderStatus = 2)
            LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OmsOrder::getOrderStatus, 2)
                    .eq(OmsOrder::getPayStatus, 2) // 只处理已支付订单
                    .isNull(OmsOrder::getPushedToPlatform) // 未推送
                    .or()
                    .eq(OmsOrder::getOrderStatus, 2)
                    .eq(OmsOrder::getPayStatus, 2)
                    .eq(OmsOrder::getPushedToPlatform, false) // 或推送失败
                    .orderByAsc(OmsOrder::getRoutingTime)
                    .last("LIMIT 50"); // 每次最多处理50单
            
            List<OmsOrder> routedOrders = omsOrderService.list(wrapper);
            
            if (routedOrders.isEmpty()) {
                log.info("没有待推送订单");
                return;
            }
            
            log.info("发现{}条待推送订单，开始处理", routedOrders.size());
            
            int successCount = 0;
            int failCount = 0;
            
            for (OmsOrder order : routedOrders) {
                try {
                    // 执行推送
                    OrderPushResult result = orderPushService.pushOrderToPlatform(order.getId());
                    
                    if (result.getSuccess()) {
                        successCount++;
                        log.info("订单推送成功: omsOrderNo={}, salesOrderId={}", 
                                order.getOmsOrderNo(), result.getPlatformOrderId());
                    } else {
                        failCount++;
                        log.error("订单推送失败: omsOrderNo={}, reason={}", 
                                order.getOmsOrderNo(), result.getErrorMessage());
                    }
                    
                } catch (Exception e) {
                    failCount++;
                    log.error("订单推送异常: omsOrderNo=" + order.getOmsOrderNo(), e);
                }
            }
            
            log.info("自动推送完成: 成功={}, 失败={}", successCount, failCount);
            
        } catch (Exception e) {
            log.error("自动推送任务执行失败", e);
        }
        
        log.info("========== 自动推送任务结束 ==========");
    }
    
    /**
     * 重试推送失败的订单
     * 每30分钟执行一次
     */
    @Scheduled(cron = "0 */30 * * * ?")
    public void retryFailedPushOrders() {
        log.info("========== 开始重试推送失败的订单 ==========");
        
        try {
            // 查询推送失败的订单 (orderStatus = 5)
            LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OmsOrder::getOrderStatus, 5)
                    .eq(OmsOrder::getPayStatus, 2) // 只处理已支付订单
                    .isNotNull(OmsOrder::getPushError)
                    .orderByAsc(OmsOrder::getUpdateTime)
                    .last("LIMIT 20"); // 每次最多重试20单
            
            List<OmsOrder> failedOrders = omsOrderService.list(wrapper);
            
            if (failedOrders.isEmpty()) {
                log.info("没有需要重试的订单");
                return;
            }
            
            log.info("发现{}条失败订单，开始重试", failedOrders.size());
            
            int successCount = 0;
            int failCount = 0;
            
            for (OmsOrder order : failedOrders) {
                try {
                    // 重试推送
                    OrderPushResult result = orderPushService.retryPushOrder(order.getId());
                    
                    if (result.getSuccess()) {
                        successCount++;
                        log.info("订单重试推送成功: omsOrderNo={}", order.getOmsOrderNo());
                    } else {
                        failCount++;
                        log.error("订单重试推送失败: omsOrderNo={}, reason={}", 
                                order.getOmsOrderNo(), result.getErrorMessage());
                    }
                    
                } catch (Exception e) {
                    failCount++;
                    log.error("订单重试推送异常: omsOrderNo=" + order.getOmsOrderNo(), e);
                }
            }
            
            log.info("重试推送完成: 成功={}, 失败={}", successCount, failCount);
            
        } catch (Exception e) {
            log.error("重试推送任务执行失败", e);
        }
        
        log.info("========== 重试推送任务结束 ==========");
    }
    
    /**
     * 订单监控和告警
     * 每小时执行一次
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void monitorOrders() {
        log.info("========== 开始订单监控和告警 ==========");
        
        try {
            // 1. 统计待路由订单
            LambdaQueryWrapper<OmsOrder> pendingWrapper = new LambdaQueryWrapper<>();
            pendingWrapper.eq(OmsOrder::getOrderStatus, 1);
            long pendingCount = omsOrderService.count(pendingWrapper);
            
            if (pendingCount > 100) {
                log.warn("⚠️ 待路由订单积压: {}条，建议检查路由服务", pendingCount);
            }
            
            // 2. 统计推送失败订单
            LambdaQueryWrapper<OmsOrder> failedWrapper = new LambdaQueryWrapper<>();
            failedWrapper.eq(OmsOrder::getOrderStatus, 5);
            long failedCount = omsOrderService.count(failedWrapper);
            
            if (failedCount > 50) {
                log.warn("⚠️ 推送失败订单过多: {}条，建议检查数据中心服务", failedCount);
            }
            
            // 3. 统计超过1小时未推送的已路由订单
            LambdaQueryWrapper<OmsOrder> timeoutWrapper = new LambdaQueryWrapper<>();
            timeoutWrapper.eq(OmsOrder::getOrderStatus, 2)
                    .lt(OmsOrder::getRoutingTime, 
                            java.time.LocalDateTime.now().minusHours(1));
            long timeoutCount = omsOrderService.count(timeoutWrapper);
            
            if (timeoutCount > 0) {
                log.warn("⚠️ 超时未推送订单: {}条，建议检查推送服务", timeoutCount);
            }
            
            log.info("订单监控统计: 待路由={}, 推送失败={}, 超时未推送={}", 
                    pendingCount, failedCount, timeoutCount);
            
        } catch (Exception e) {
            log.error("订单监控任务执行失败", e);
        }
        
        log.info("========== 订单监控任务结束 ==========");
    }
}
