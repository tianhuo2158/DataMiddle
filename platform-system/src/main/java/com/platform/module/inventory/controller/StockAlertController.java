package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.dto.StockQueryDTO;
import com.platform.module.inventory.service.StockAlertService;
import com.platform.module.inventory.vo.StockAlertVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 库存预警控制器
 *
 * @author platform
 * @since 2026-01-14
 */
@Tag(name = "库存预警管理", description = "库存预警扫描、查询、处理等功能")
@RestController
@RequestMapping("/inventory/alert")
@RequiredArgsConstructor
public class StockAlertController {

    private final StockAlertService stockAlertService;

    /**
     * 分页查询预警列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询预警列表")
    public Result<IPage<StockAlertVO>> pageList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            StockQueryDTO query) {
        Page<StockAlertVO> page = new Page<>(pageNum, pageSize);
        IPage<StockAlertVO> result = stockAlertService.pageList(page, query);
        return Result.success(result);
    }

    /**
     * 获取未处理预警数量
     */
    @GetMapping("/unhandled-count")
    @Operation(summary = "获取未处理预警数量")
    public Result<Integer> getUnhandledCount(
            @Parameter(description = "仓库ID") @RequestParam(required = false) Long warehouseId,
            @Parameter(description = "商品ID") @RequestParam(required = false) Long productId) {
        Integer count = stockAlertService.getUnhandledCount(warehouseId, productId);
        return Result.success(count);
    }

    /**
     * 获取预警详情
     */
    @GetMapping("/{alertId}")
    @Operation(summary = "获取预警详情")
    public Result<StockAlertVO> getDetail(
            @Parameter(description = "预警ID") @PathVariable Long alertId) {
        StockAlertVO alert = stockAlertService.getDetail(alertId);
        if (alert == null) {
            return Result.error("预警记录不存在");
        }
        return Result.success(alert);
    }

    /**
     * 处理预警
     */
    @PostMapping("/handle/{alertId}")
    @Operation(summary = "处理预警")
    public Result<Void> handleAlert(
            @Parameter(description = "预警ID") @PathVariable Long alertId,
            @Parameter(description = "处理人") @RequestParam String handler,
            @Parameter(description = "处理备注") @RequestParam(required = false) String handleRemark) {
        stockAlertService.handleAlert(alertId, handler, handleRemark);
        return Result.success();
    }

    /**
     * 批量处理预警
     */
    @PostMapping("/batch-handle")
    @Operation(summary = "批量处理预警")
    public Result<Void> batchHandleAlerts(
            @Parameter(description = "预警ID列表") @RequestBody List<Long> alertIds,
            @Parameter(description = "处理人") @RequestParam String handler,
            @Parameter(description = "处理备注") @RequestParam(required = false) String handleRemark) {
        stockAlertService.batchHandleAlerts(alertIds, handler, handleRemark);
        return Result.success();
    }

    /**
     * 忽略预警
     */
    @PostMapping("/ignore/{alertId}")
    @Operation(summary = "忽略预警")
    public Result<Void> ignoreAlert(
            @Parameter(description = "预警ID") @PathVariable Long alertId,
            @Parameter(description = "处理人") @RequestParam String handler,
            @Parameter(description = "忽略原因") @RequestParam String reason) {
        stockAlertService.ignoreAlert(alertId, handler, reason);
        return Result.success();
    }

    /**
     * 发送预警通知
     */
    @PostMapping("/notify/{alertId}")
    @Operation(summary = "发送预警通知")
    public Result<Void> sendNotification(
            @Parameter(description = "预警ID") @PathVariable Long alertId,
            @Parameter(description = "通知类型:EMAIL,SMS,SYSTEM") @RequestParam String notifyType) {
        stockAlertService.sendNotification(alertId, notifyType);
        return Result.success();
    }

    /**
     * 批量发送预警通知
     */
    @PostMapping("/batch-notify")
    @Operation(summary = "批量发送预警通知")
    public Result<Void> batchSendNotifications(
            @Parameter(description = "预警ID列表") @RequestBody List<Long> alertIds,
            @Parameter(description = "通知类型:EMAIL,SMS,SYSTEM") @RequestParam String notifyType) {
        stockAlertService.batchSendNotifications(alertIds, notifyType);
        return Result.success();
    }

    /**
     * 获取预警统计
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取预警统计")
    public Result<Map<String, Object>> getStatistics(
            @Parameter(description = "仓库ID") @RequestParam(required = false) Long warehouseId,
            @Parameter(description = "开始日期") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) String endDate) {
        Map<String, Object> stats = stockAlertService.getAlertStatistics(warehouseId, startDate, endDate);
        return Result.success(stats);
    }

    /**
     * 手动触发预警扫描
     */
    @PostMapping("/scan")
    @Operation(summary = "手动触发预警扫描")
    public Result<Void> scanAlerts() {
        stockAlertService.scanAndGenerateAlerts();
        return Result.success();
    }
}
