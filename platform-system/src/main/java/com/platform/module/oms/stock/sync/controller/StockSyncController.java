package com.platform.module.oms.stock.sync.controller;

import com.platform.common.result.Result;
import com.platform.module.oms.stock.sync.adapter.PlatformAdapterFactory;
import com.platform.module.oms.stock.sync.dto.PlatformStockStatus;
import com.platform.module.oms.stock.sync.dto.StockSyncRequest;
import com.platform.module.oms.stock.sync.dto.StockSyncResult;
import com.platform.module.oms.stock.sync.service.StockSyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 多平台库存同步Controller
 */
@Tag(name = "OMS - 多平台库存同步")
@RestController
@RequestMapping("/oms/stock/sync")
public class StockSyncController {
    
    @Autowired
    private StockSyncService stockSyncService;
    
    @Autowired
    private PlatformAdapterFactory adapterFactory;
    
    @Operation(summary = "推送库存到平台")
    @PostMapping("/push")
    public Result<StockSyncResult> pushStock(@RequestBody StockSyncRequest request) {
        StockSyncResult result = stockSyncService.pushStockToPlatform(request);
        return Result.success("库存推送完成", result);
    }
    
    @Operation(summary = "批量推送库存")
    @PostMapping("/push/batch")
    public Result<List<StockSyncResult>> batchPushStock(@RequestBody List<StockSyncRequest> requests) {
        List<StockSyncResult> results = stockSyncService.batchPushStock(requests);
        return Result.success("批量推送完成", results);
    }
    
    @Operation(summary = "从平台拉取库存")
    @GetMapping("/pull")
    public Result<PlatformStockStatus> pullStock(
            @RequestParam String platform,
            @RequestParam String sku) {
        PlatformStockStatus status = stockSyncService.pullStockFromPlatform(platform, sku);
        return Result.success("拉取库存成功", status);
    }
    
    @Operation(summary = "测试平台连接")
    @GetMapping("/test")
    public Result<Boolean> testConnection(@RequestParam String platform) {
        boolean connected = stockSyncService.testPlatformConnection(platform);
        return Result.success("测试完成", connected);
    }
    
    @Operation(summary = "获取支持的平台列表")
    @GetMapping("/platforms")
    public Result<List<String>> getSupportedPlatforms() {
        List<String> platforms = adapterFactory.getSupportedPlatforms();
        return Result.success("查询成功", platforms);
    }
    
    @Operation(summary = "触发定时同步")
    @PostMapping("/scheduled")
    public Result<String> scheduledSync(@RequestParam String syncMode) {
        stockSyncService.scheduledSync(syncMode);
        return Result.success("同步任务已启动", null);
    }
}
