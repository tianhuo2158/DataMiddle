package com.platform.module.event.controller;

import com.platform.common.result.Result;
import com.platform.module.event.service.DataSyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 数据同步API
 * 提供给小程序/POS/OMS等外部系统调用
 * 
 * @author platform
 * @since 2026-01-10
 */
@Tag(name = "数据同步API", description = "提供实时数据查询和同步服务")
@RestController
@RequestMapping("/data-sync")
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
public class DataSyncController {
    
    private final DataSyncService dataSyncService;
    
    @Operation(summary = "获取实时库存", description = "给小程序/POS查询商品实时库存")
    @GetMapping("/stock/realtime")
    public Result<BigDecimal> getRealTimeStock(
            @RequestParam Long productId,
            @RequestParam Long warehouseId) {
        BigDecimal stock = dataSyncService.getRealTimeStock(productId, warehouseId);
        return Result.success(stock);
    }
    
    @Operation(summary = "批量获取实时库存", description = "批量查询多个商品的实时库存")
    @PostMapping("/stock/realtime/batch")
    public Result<Map<Long, BigDecimal>> getRealTimeStockBatch(
            @RequestBody List<Long> productIds,
            @RequestParam Long warehouseId) {
        Map<Long, BigDecimal> stockMap = dataSyncService.getRealTimeStockBatch(productIds, warehouseId);
        return Result.success(stockMap);
    }
}
