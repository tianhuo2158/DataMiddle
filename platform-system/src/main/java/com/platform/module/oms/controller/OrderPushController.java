package com.platform.module.oms.controller;

import com.platform.common.result.Result;
import com.platform.module.oms.dto.OrderPushResult;
import com.platform.module.oms.service.push.IOrderPushService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单推送Controller
 */
@Slf4j
@RestController
@RequestMapping("/oms/push")
@RequiredArgsConstructor
@Tag(name = "订单推送管理", description = "推送OMS订单到数据中心")
public class OrderPushController {
    
    private final IOrderPushService orderPushService;
    
    /**
     * 推送单个订单到数据中心
     */
    @PostMapping("/order/{omsOrderId}")
    @Operation(summary = "推送订单到数据中心", description = "将OMS订单推送到数据中心，创建销售订单")
    public Result<OrderPushResult> pushOrder(
            @Parameter(description = "OMS订单ID") @PathVariable Long omsOrderId
    ) {
        log.info("推送订单到数据中心, omsOrderId: {}", omsOrderId);
        
        OrderPushResult result = orderPushService.pushOrderToPlatform(omsOrderId);
        
        if (result.getSuccess()) {
            return Result.success("订单推送成功", result);
        } else {
            return Result.error(result.getErrorMessage());
        }
    }
    
    /**
     * 批量推送订单
     */
    @PostMapping("/batch")
    @Operation(summary = "批量推送订单", description = "批量推送多个OMS订单到数据中心")
    public Result<BatchPushResult> batchPush(
            @Parameter(description = "OMS订单ID列表") @RequestBody List<Long> omsOrderIds
    ) {
        log.info("批量推送订单, 数量: {}", omsOrderIds.size());
        
        int successCount = orderPushService.batchPushOrders(omsOrderIds);
        
        BatchPushResult result = new BatchPushResult();
        result.setTotalCount(omsOrderIds.size());
        result.setSuccessCount(successCount);
        result.setFailCount(omsOrderIds.size() - successCount);
        
        return Result.success("批量推送完成", result);
    }
    
    /**
     * 重试推送失败的订单
     */
    @PostMapping("/retry/{omsOrderId}")
    @Operation(summary = "重试推送订单", description = "重新推送之前失败的订单")
    public Result<OrderPushResult> retryPush(
            @Parameter(description = "OMS订单ID") @PathVariable Long omsOrderId
    ) {
        log.info("重试推送订单, omsOrderId: {}", omsOrderId);
        
        OrderPushResult result = orderPushService.retryPushOrder(omsOrderId);
        
        if (result.getSuccess()) {
            return Result.success("订单推送成功", result);
        } else {
            return Result.error(result.getErrorMessage());
        }
    }
    
    /**
     * 批量推送结果
     */
    @lombok.Data
    public static class BatchPushResult {
        private Integer totalCount;
        private Integer successCount;
        private Integer failCount;
    }
}
