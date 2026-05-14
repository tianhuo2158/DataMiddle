package com.platform.module.inventory.controller;

import com.platform.common.result.Result;
import com.platform.module.inventory.service.SafetyStockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 安全库存控制器
 */
@Slf4j
@RestController
@RequestMapping("/inventory/safety-stock")
@Tag(name = "安全库存管理")
public class SafetyStockController {
    
    @Autowired
    private SafetyStockService safetyStockService;
    
    @GetMapping("/alerts")
    @Operation(summary = "获取库存预警列表")
    public Result<?> getAlerts(@RequestParam(required = false) Long warehouseId,
                          @RequestParam(required = false) Integer alertLevel) {
        try {
            return Result.success(safetyStockService.getAlertList(warehouseId, alertLevel));
        } catch (Exception e) {
            log.error("获取库存预警失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/replenish-suggestions")
    @Operation(summary = "获取补货建议")
    public Result<?> getReplenishSuggestions(@RequestParam(required = false) Long warehouseId,
                                        @RequestParam(required = false) Integer priority) {
        try {
            return Result.success(safetyStockService.getReplenishSuggestions(warehouseId, priority));
        } catch (Exception e) {
            log.error("获取补货建议失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/calculate-replenish")
    @Operation(summary = "计算补货量")
    public Result<?> calculateReplenishQty(@RequestParam Long productId,
                                      @RequestParam Long warehouseId,
                                      @RequestParam Long legalEntityId) {
        try {
            return Result.success(safetyStockService.calculateReplenishQty(productId, warehouseId, legalEntityId));
        } catch (Exception e) {
            log.error("计算补货量失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
