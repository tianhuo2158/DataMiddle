package com.platform.module.oms.controller;

import com.platform.common.result.Result;
import com.platform.module.oms.entity.OmsOrder;
import com.platform.module.oms.service.IOmsOrderService;
import com.platform.module.oms.service.pull.IPlatformPullService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 订单拉取Controller
 */
@Slf4j
@RestController
@RequestMapping("/oms/pull")
@RequiredArgsConstructor
@Tag(name = "订单拉取管理", description = "从电商平台拉取订单")
public class OrderPullController {
    
    private final List<IPlatformPullService> pullServices;
    private final IOmsOrderService omsOrderService;
    
    /**
     * 手动拉取指定平台订单
     */
    @PostMapping("/manual")
    @Operation(summary = "手动拉取订单")
    public Result<Map<String, Object>> manualPull(
            @Parameter(description = "平台类型") @RequestParam String platformType,
            @Parameter(description = "开始时间") @RequestParam String startTime,
            @Parameter(description = "结束时间") @RequestParam String endTime
    ) {
        log.info("手动拉取订单, platformType: {}, startTime: {}, endTime: {}", 
                platformType, startTime, endTime);
        
        // 查找对应平台的拉单服务
        IPlatformPullService pullService = findPullService(platformType);
        if (pullService == null) {
            return Result.error("不支持的平台类型: " + platformType);
        }
        
        // 拉取订单
        LocalDateTime start = LocalDateTime.parse(startTime);
        LocalDateTime end = LocalDateTime.parse(endTime);
        List<OmsOrder> orders = pullService.pullOrders(start, end);
        
        // 保存订单
        int savedCount = 0;
        int duplicateCount = 0;
        
        for (OmsOrder order : orders) {
            // 检查订单是否已存在
            OmsOrder existing = omsOrderService.getByPlatformOrderNo(
                    order.getPlatformOrderNo(), 
                    order.getPlatformType()
            );
            
            if (existing == null) {
                omsOrderService.createOrder(order);
                savedCount++;
            } else {
                duplicateCount++;
            }
        }
        
        Map<String, Object> result = Map.of(
                "totalPulled", orders.size(),
                "saved", savedCount,
                "duplicate", duplicateCount
        );
        
        return Result.success("订单拉取完成", result);
    }
    
    /**
     * 快速拉取指定平台订单（使用默认时间范围：最近24小时）
     */
    @PostMapping("/{platformType}")
    @Operation(summary = "快速拉取订单", description = "拉取指定平台最近24小时的订单")
    public Result<Map<String, Object>> quickPull(
            @Parameter(description = "平台类型：TAOBAO/JD/PDD/DOUYIN") 
            @PathVariable String platformType
    ) {
        log.info("快速拉取订单, platformType: {}", platformType);
        
        // 查找对应平台的拉单服务
        IPlatformPullService pullService = findPullService(platformType);
        if (pullService == null) {
            return Result.error("不支持的平台类型: " + platformType);
        }
        
        // 默认拉取最近24小时的订单
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusHours(24);
        
        log.info("拉取时间范围: {} 至 {}", start, end);
        
        // 拉取订单
        List<OmsOrder> orders = pullService.pullOrders(start, end);
        
        // 保存订单
        int savedCount = 0;
        int duplicateCount = 0;
        
        for (OmsOrder order : orders) {
            // 检查订单是否已存在
            if (omsOrderService.existsByPlatformOrderNo(order.getPlatformOrderNo())) {
                duplicateCount++;
                log.debug("订单已存在，跳过: {}", order.getPlatformOrderNo());
            } else {
                omsOrderService.createOrder(order);
                savedCount++;
                log.info("保存新订单: {}", order.getPlatformOrderNo());
            }
        }
        
        Map<String, Object> result = Map.of(
                "platformType", platformType,
                "timeRange", start + " ~ " + end,
                "totalPulled", orders.size(),
                "saved", savedCount,
                "duplicate", duplicateCount
        );
        
        log.info("拉单完成: 平台={}, 拉取={}, 保存={}, 重复={}", 
                platformType, orders.size(), savedCount, duplicateCount);
        
        return Result.success("订单拉取完成", result);
    }
    
    /**
     * 拉取所有平台订单
     */
    @PostMapping("/all")
    @Operation(summary = "拉取所有平台订单")
    public Result<Map<String, Object>> pullAll(
            @Parameter(description = "开始时间") @RequestParam String startTime,
            @Parameter(description = "结束时间") @RequestParam String endTime
    ) {
        log.info("拉取所有平台订单, startTime: {}, endTime: {}", startTime, endTime);
        
        LocalDateTime start = LocalDateTime.parse(startTime);
        LocalDateTime end = LocalDateTime.parse(endTime);
        
        int totalPulled = 0;
        int totalSaved = 0;
        
        for (IPlatformPullService pullService : pullServices) {
            List<OmsOrder> orders = pullService.pullOrders(start, end);
            totalPulled += orders.size();
            
            for (OmsOrder order : orders) {
                OmsOrder existing = omsOrderService.getByPlatformOrderNo(
                        order.getPlatformOrderNo(),
                        order.getPlatformType()
                );
                
                if (existing == null) {
                    omsOrderService.createOrder(order);
                    totalSaved++;
                }
            }
        }
        
        Map<String, Object> result = Map.of(
                "totalPulled", totalPulled,
                "totalSaved", totalSaved
        );
        
        return Result.success("所有平台订单拉取完成", result);
    }
    
    /**
     * 查找拉单服务
     */
    private IPlatformPullService findPullService(String platformType) {
        return pullServices.stream()
                .filter(service -> service.getPlatformType().equals(platformType))
                .findFirst()
                .orElse(null);
    }
}
