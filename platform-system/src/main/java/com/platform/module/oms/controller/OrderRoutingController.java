package com.platform.module.oms.controller;

import com.platform.common.result.Result;
import com.platform.module.oms.dto.MultiWarehouseRoutingResult;
import com.platform.module.oms.dto.OrderRoutingRequest;
import com.platform.module.oms.dto.OrderRoutingResult;
import com.platform.module.oms.service.routing.IOrderRoutingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 订单路由Controller
 */
@Slf4j
@RestController
@RequestMapping("/oms/routing")
@RequiredArgsConstructor
@Tag(name = "订单路由管理", description = "订单智能路由，选择最优仓库发货")
public class OrderRoutingController {
    
    private final IOrderRoutingService orderRoutingService;
    
    /**
     * Phase E: 场景化路由（支持虚拟仓感知 + 前置仓优先 + Haversine精确距离）
     */
    @PostMapping("/route-with-scene")
    @Operation(summary = "场景化智能路由",
            description = "支持 businessScene(NORMAL/SECKILL/PRESALE/FESTIVAL/CAMPAIGN)，" +
                    "秒杀/预售走虚拟仓，普通订单前置仓优先+Haversine精确距离")
    public Result<OrderRoutingResult> routeWithScene(@RequestBody OrderRoutingRequest request) {
        log.info("场景化路由请求: scene={}, lat={}, lng={}",
                request.getBusinessScene(), request.getReceiverLatitude(), request.getReceiverLongitude());
        OrderRoutingResult result = orderRoutingService.routeOrder(request);
        // Always return code=200; check result.success field for routing outcome
        return Result.success(result.getSuccess() ? "Route success" : result.getErrorMessage(), result);
    }

    /**
     * 路由订单（根据请求参数）
     */
    @PostMapping("/route")
    @Operation(summary = "路由订单", description = "根据订单信息智能路由到最优仓库")
    public Result<OrderRoutingResult> routeOrder(@RequestBody OrderRoutingRequest request) {
        log.info("收到订单路由请求: {}", request);
        
        OrderRoutingResult result = orderRoutingService.routeOrder(request);
        return Result.success(result.getSuccess() ? "Route success" : result.getErrorMessage(), result);
    }
    
    /**
     * 路由OMS订单（根据订单ID）
     */
    @PostMapping("/route-order/{omsOrderId}")
    @Operation(summary = "路由OMS订单", description = "为已存在的OMS订单执行路由")
    public Result<OrderRoutingResult> routeOmsOrder(
            @Parameter(description = "OMS订单ID") @PathVariable Long omsOrderId,
            @Parameter(description = "是否应用路由结果") @RequestParam(defaultValue = "true") Boolean applyResult
    ) {
        log.info("路由OMS订单, omsOrderId: {}, applyResult: {}", omsOrderId, applyResult);
        
        OrderRoutingResult result = orderRoutingService.routeOrder(omsOrderId);
        
        if (!result.getSuccess()) {
            return Result.error(result.getErrorMessage());
        }
        
        // 如果需要应用路由结果
        if (applyResult) {
            boolean applied = orderRoutingService.applyRoutingResult(omsOrderId, result);
            if (!applied) {
                return Result.error("路由结果应用失败");
            }
            log.info("路由结果已应用到订单: {}", omsOrderId);
        }
        
        return Result.success("订单路由成功", result);
    }
    
    /**
     * 多仓拆单路由（智能拆单）
     */
    @PostMapping("/route-with-split/{omsOrderId}")
    @Operation(summary = "多仓拆单路由", description = "当单个仓库库存不足时，智能拆分到多个仓库")
    public Result<MultiWarehouseRoutingResult> routeOrderWithSplit(
            @Parameter(description = "OMS订单ID") @PathVariable Long omsOrderId,
            @Parameter(description = "是否应用路由结果") @RequestParam(defaultValue = "true") Boolean applyResult
    ) {
        log.info("多仓拆单路由, omsOrderId: {}, applyResult: {}", omsOrderId, applyResult);
        
        MultiWarehouseRoutingResult result = orderRoutingService.routeOrderWithSplit(omsOrderId);
        
        if (!result.getSuccess()) {
            return Result.error(result.getErrorMessage());
        }
        
        // 如果需要应用路由结果
        if (applyResult && result.getNeedSplit()) {
            boolean applied = orderRoutingService.applyMultiWarehouseRouting(omsOrderId, result);
            if (!applied) {
                return Result.error("多仓拆单路由结果应用失败");
            }
            log.info("多仓拆单路由结果已应用: 原订单={}, 拆分数={}", omsOrderId, result.getSplitCount());
        }
        
        String message = result.getNeedSplit() ? 
                String.format("订单已拆分为%d个子订单", result.getSplitCount()) : 
                "单仓可满足，无需拆单";
        
        return Result.success(message, result);
    }
    
    /**
     * 批量路由订单
     */
    @PostMapping("/batch-route")
    @Operation(summary = "批量路由订单", description = "批量为多个订单执行路由")
    public Result<BatchRoutingResult> batchRoute(
            @Parameter(description = "OMS订单ID列表") @RequestBody java.util.List<Long> omsOrderIds
    ) {
        log.info("批量路由订单, 订单数量: {}", omsOrderIds.size());
        
        int successCount = 0;
        int failCount = 0;
        
        for (Long orderId : omsOrderIds) {
            try {
                OrderRoutingResult result = orderRoutingService.routeOrder(orderId);
                if (result.getSuccess()) {
                    orderRoutingService.applyRoutingResult(orderId, result);
                    successCount++;
                } else {
                    failCount++;
                }
            } catch (Exception e) {
                log.error("路由订单失败, orderId: {}", orderId, e);
                failCount++;
            }
        }
        
        BatchRoutingResult batchResult = new BatchRoutingResult();
        batchResult.setTotalCount(omsOrderIds.size());
        batchResult.setSuccessCount(successCount);
        batchResult.setFailCount(failCount);
        
        return Result.success("批量路由完成", batchResult);
    }
    
    /**
     * 批量路由结果
     */
    @lombok.Data
    public static class BatchRoutingResult {
        private Integer totalCount;
        private Integer successCount;
        private Integer failCount;
    }
}
