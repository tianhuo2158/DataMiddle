package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.entity.StockAlertLog;
import com.platform.module.inventory.service.StockAlertLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 库存预警日志Controller
 *
 * @author platform
 * @since 2026-02-12
 */
@Slf4j
@RestController
@RequestMapping("/inventory/alert-log")
@Tag(name = "Stock Alert Log", description = "库存预警日志管理")
public class StockAlertLogController {

    @Resource
    private StockAlertLogService alertLogService;

    @PostMapping("/trigger")
    @Operation(summary = "手动触发预警检查")
    public Result<Integer> triggerAlertCheck() {
        log.info("Manually triggering alert check");
        int alertCount = alertLogService.triggerAlertCheck();
        return Result.success("Alert check completed", alertCount);
    }

    @GetMapping("/list")
    @Operation(summary = "查询预警日志列表")
    public Result<IPage<StockAlertLog>> listAlertLogs(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String alertType,
            @RequestParam(required = false) String alertLevel,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long productId) {
        log.info("Querying alert logs: page={}, size={}, type={}, level={}, status={}, warehouse={}, product={}",
                pageNum, pageSize, alertType, alertLevel, status, warehouseId, productId);
        
        Page<StockAlertLog> page = new Page<>(pageNum, pageSize);
        IPage<StockAlertLog> result = alertLogService.listAlertLogs(page, alertType, alertLevel,
                status, warehouseId, productId);
        return Result.success("Query successful", result);
    }

    @PutMapping("/{id}/confirm")
    @Operation(summary = "确认预警")
    public Result<Void> confirmAlert(@PathVariable Long id, @RequestParam Long confirmedBy) {
        log.info("Confirming alert: {} by user: {}", id, confirmedBy);
        boolean success = alertLogService.confirmAlert(id, confirmedBy);
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Alert confirmed successfully");
            return result;
        }
        return Result.fail("Failed to confirm alert");
    }

    @PutMapping("/{id}/handle")
    @Operation(summary = "处理预警")
    public Result<Void> handleAlert(
            @PathVariable Long id,
            @RequestParam Long handledBy,
            @RequestParam String handleMethod,
            @RequestParam(required = false) String handleResult) {
        log.info("Handling alert: {} by user: {}, method: {}", id, handledBy, handleMethod);
        boolean success = alertLogService.handleAlert(id, handledBy, handleMethod, handleResult);
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Alert handled successfully");
            return result;
        }
        return Result.fail("Failed to handle alert");
    }

    @PutMapping("/{id}/close")
    @Operation(summary = "关闭预警")
    public Result<Void> closeAlert(
            @PathVariable Long id,
            @RequestParam Long closedBy,
            @RequestParam(required = false) String closeReason) {
        log.info("Closing alert: {} by user: {}", id, closedBy);
        boolean success = alertLogService.closeAlert(id, closedBy, closeReason);
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Alert closed successfully");
            return result;
        }
        return Result.fail("Failed to close alert");
    }

    @PostMapping("/batch-ignore")
    @Operation(summary = "批量忽略预警")
    public Result<Integer> batchIgnoreAlerts(@RequestBody List<Long> ids, @RequestParam Long closedBy) {
        log.info("Batch ignoring {} alerts by user: {}", ids.size(), closedBy);
        int count = alertLogService.batchIgnoreAlerts(ids, closedBy);
        return Result.success("Alerts ignored successfully", count);
    }

    @GetMapping("/statistics")
    @Operation(summary = "查询预警统计信息")
    public Result<Map<String, Object>> getStatistics() {
        log.info("Querying alert statistics");
        Map<String, Object> stats = alertLogService.getAlertStatistics();
        return Result.success("Query successful", stats);
    }

    @GetMapping("/product/{productId}/history")
    @Operation(summary = "查询商品预警历史")
    public Result<List<StockAlertLog>> getProductHistory(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("Querying alert history for product: {}, limit: {}", productId, limit);
        List<StockAlertLog> history = alertLogService.getProductAlertHistory(productId, limit);
        return Result.success("Query successful", history);
    }
}
