package com.platform.module.oms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.common.result.Result;
import com.platform.module.oms.entity.OmsOrder;
import com.platform.module.oms.enums.OmsOrderStatus;
import com.platform.module.oms.service.IOmsOrderService;
import com.platform.module.oms.service.OmsOrderOrchestrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * OMS监控Controller
 */
@Slf4j
@RestController
@RequestMapping("/oms/monitor")
@RequiredArgsConstructor
@Tag(name = "OMS监控管理", description = "订单统计、监控和告警")
public class OmsMonitorController {
    
    private final IOmsOrderService omsOrderService;
    private final OmsOrderOrchestrationService orchestrationService;
    
    /**
     * 获取订单统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "订单统计信息", description = "获取各状态订单的统计数据")
    public Result<OrderStatistics> getOrderStatistics() {
        log.info("查询订单统计信息");
        
        OrderStatistics statistics = new OrderStatistics();
        
        // 统计各状态订单数量
        Map<String, Long> statusCount = new LinkedHashMap<>();
        for (OmsOrderStatus status : OmsOrderStatus.values()) {
            LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OmsOrder::getOrderStatus, status.getCode());
            long count = omsOrderService.count(wrapper);
            statusCount.put(status.getName(), count);
        }
        statistics.setStatusCount(statusCount);
        
        // 总订单数
        long totalCount = omsOrderService.count();
        statistics.setTotalCount(totalCount);
        
        // 今日订单数
        LambdaQueryWrapper<OmsOrder> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.ge(OmsOrder::getCreateTime, 
                java.time.LocalDateTime.now().toLocalDate().atStartOfDay());
        long todayCount = omsOrderService.count(todayWrapper);
        statistics.setTodayCount(todayCount);
        
        // 待处理订单数（待路由 + 已路由）
        LambdaQueryWrapper<OmsOrder> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.in(OmsOrder::getOrderStatus, 1, 2);
        long pendingCount = omsOrderService.count(pendingWrapper);
        statistics.setPendingCount(pendingCount);
        
        // 异常订单数
        LambdaQueryWrapper<OmsOrder> exceptionWrapper = new LambdaQueryWrapper<>();
        exceptionWrapper.eq(OmsOrder::getOrderStatus, OmsOrderStatus.EXCEPTION.getCode());
        long exceptionCount = omsOrderService.count(exceptionWrapper);
        statistics.setExceptionCount(exceptionCount);
        
        return Result.success("查询成功", statistics);
    }
    
    /**
     * 获取待处理订单列表
     */
    @GetMapping("/pending-orders")
    @Operation(summary = "待处理订单列表", description = "获取需要人工介入的订单")
    public Result<List<OmsOrder>> getPendingOrders(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "50") Integer limit
    ) {
        log.info("查询待处理订单, limit: {}", limit);
        
        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(OmsOrder::getOrderStatus, 1, 2, 5) // 待路由、已路由、异常
                .orderByAsc(OmsOrder::getCreateTime)
                .last("LIMIT " + limit);
        
        List<OmsOrder> orders = omsOrderService.list(wrapper);
        
        return Result.success("查询成功", orders);
    }
    
    /**
     * 获取异常订单列表
     */
    @GetMapping("/exception-orders")
    @Operation(summary = "异常订单列表", description = "获取处理失败的订单")
    public Result<List<OmsOrder>> getExceptionOrders(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "50") Integer limit
    ) {
        log.info("查询异常订单, limit: {}", limit);
        
        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsOrder::getOrderStatus, OmsOrderStatus.EXCEPTION.getCode())
                .orderByDesc(OmsOrder::getUpdateTime)
                .last("LIMIT " + limit);
        
        List<OmsOrder> orders = omsOrderService.list(wrapper);
        
        return Result.success("查询成功", orders);
    }
    
    /**
     * 手动处理订单完整流程
     */
    @PostMapping("/process-order/{orderId}")
    @Operation(summary = "处理订单完整流程", description = "手动触发订单的路由+推送流程")
    public Result<OmsOrderOrchestrationService.OmsOrderProcessResult> processOrder(
            @Parameter(description = "订单ID") @PathVariable Long orderId
    ) {
        log.info("手动处理订单完整流程, orderId: {}", orderId);
        
        OmsOrderOrchestrationService.OmsOrderProcessResult result = 
                orchestrationService.processOrderFullFlow(orderId);
        
        if (result.getSuccess()) {
            return Result.success("订单处理成功", result);
        } else {
            return Result.error(result.getErrorMessage());
        }
    }
    
    /**
     * 批量处理待处理订单
     */
    @PostMapping("/batch-process-pending")
    @Operation(summary = "批量处理待处理订单", description = "批量处理待路由和已路由的订单")
    public Result<OmsOrderOrchestrationService.BatchProcessResult> batchProcessPending(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "50") Integer limit
    ) {
        log.info("批量处理待处理订单, limit: {}", limit);
        
        // 查询待处理订单
        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(OmsOrder::getOrderStatus, 1, 2)
                .orderByAsc(OmsOrder::getCreateTime)
                .last("LIMIT " + limit);
        
        List<OmsOrder> orders = omsOrderService.list(wrapper);
        List<Long> orderIds = orders.stream()
                .map(OmsOrder::getId)
                .collect(Collectors.toList());
        
        if (orderIds.isEmpty()) {
            return Result.error("没有待处理订单");
        }
        
        OmsOrderOrchestrationService.BatchProcessResult result = 
                orchestrationService.batchProcessOrders(orderIds);
        
        return Result.success("批量处理完成", result);
    }
    
    /**
     * 健康检查
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查OMS系统健康状态")
    public Result<HealthStatus> healthCheck() {
        HealthStatus health = new HealthStatus();
        health.setStatus("healthy");
        health.setTimestamp(java.time.LocalDateTime.now());
        
        // 检查待处理订单积压
        LambdaQueryWrapper<OmsOrder> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(OmsOrder::getOrderStatus, 1);
        long pendingCount = omsOrderService.count(pendingWrapper);
        
        if (pendingCount > 100) {
            health.setStatus("warning");
            health.addWarning("待路由订单积压: " + pendingCount + "条");
        }
        
        // 检查异常订单
        LambdaQueryWrapper<OmsOrder> exceptionWrapper = new LambdaQueryWrapper<>();
        exceptionWrapper.eq(OmsOrder::getOrderStatus, 5);
        long exceptionCount = omsOrderService.count(exceptionWrapper);
        
        if (exceptionCount > 50) {
            health.setStatus("warning");
            health.addWarning("异常订单过多: " + exceptionCount + "条");
        }
        
        return Result.success(health);
    }
    
    /**
     * 订单统计
     */
    @Data
    public static class OrderStatistics {
        /**
         * 总订单数
         */
        private Long totalCount;
        
        /**
         * 今日订单数
         */
        private Long todayCount;
        
        /**
         * 待处理订单数
         */
        private Long pendingCount;
        
        /**
         * 异常订单数
         */
        private Long exceptionCount;
        
        /**
         * 各状态订单数量
         */
        private Map<String, Long> statusCount;
    }
    
    /**
     * 健康状态
     */
    @Data
    public static class HealthStatus {
        /**
         * 状态: healthy/warning/error
         */
        private String status;
        
        /**
         * 时间戳
         */
        private java.time.LocalDateTime timestamp;
        
        /**
         * 告警信息
         */
        private java.util.List<String> warnings = new java.util.ArrayList<>();
        
        public void addWarning(String warning) {
            warnings.add(warning);
        }
    }
}
