package com.platform.module.scheduler.controller;

import com.platform.common.result.Result;
import com.platform.module.scheduler.dto.OrderCallbackRequest;
import com.platform.module.scheduler.service.OrderCallbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 订单状态回调接口 - 数据调度层
 * 供外部系统（WMS/旺店通/OMS）回调订单状态
 * 
 * @author platform
 * @since 2026-01-11
 */
@Slf4j
@RestController
@RequestMapping("/scheduler/order-callback")
@RequiredArgsConstructor
@Tag(name = "数据调度-订单回调", description = "订单状态回调接口（供WMS/旺店通/OMS回调）")
public class OrderCallbackController {
    
    private final OrderCallbackService orderCallbackService;
    
    /**
     * WMS仓库系统回调 - 订单状态更新
     */
    @Operation(summary = "WMS订单状态回调", description = "WMS仓库系统回调订单状态（拣货完成/打包完成/已发货等）")
    @PostMapping("/wms")
    public Result<Void> wmsCallback(@RequestBody OrderCallbackRequest request) {
        log.info("收到WMS订单状态回调: orderNo={}, status={}", request.getOrderNo(), request.getOrderStatus());
        
        request.setCallbackType("WMS");
        orderCallbackService.handleOrderCallback(request);
        
        return Result.success();
    }
    
    /**
     * 旺店通ERP系统回调 - 订单状态更新
     */
    @Operation(summary = "旺店通订单状态回调", description = "旺店通ERP系统回调订单状态")
    @PostMapping("/wdt")
    public Result<Void> wdtCallback(@RequestBody OrderCallbackRequest request) {
        log.info("收到旺店通订单状态回调: orderNo={}, status={}", request.getOrderNo(), request.getOrderStatus());
        
        request.setCallbackType("WDT");
        orderCallbackService.handleOrderCallback(request);
        
        return Result.success();
    }
    
    /**
     * OMS订单系统回调 - 订单状态更新
     */
    @Operation(summary = "OMS订单状态回调", description = "OMS订单管理系统回调订单状态")
    @PostMapping("/oms")
    public Result<Void> omsCallback(@RequestBody OrderCallbackRequest request) {
        log.info("收到OMS订单状态回调: orderNo={}, status={}", request.getOrderNo(), request.getOrderStatus());
        
        request.setCallbackType("OMS");
        orderCallbackService.handleOrderCallback(request);
        
        return Result.success();
    }
    
    /**
     * 通用回调接口（兼容未知系统）
     */
    @Operation(summary = "通用订单状态回调", description = "通用订单状态回调接口")
    @PostMapping("/generic")
    public Result<Void> genericCallback(@RequestBody OrderCallbackRequest request) {
        log.info("收到通用订单状态回调: orderNo={}, status={}, type={}", 
                request.getOrderNo(), request.getOrderStatus(), request.getCallbackType());
        
        orderCallbackService.handleOrderCallback(request);
        
        return Result.success();
    }
}
