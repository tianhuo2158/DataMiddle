package com.platform.module.analytics.controller;

import com.platform.common.result.Result;
import com.platform.module.analytics.entity.EtlSyncLog;
import com.platform.module.analytics.entity.EtlTaskDetail;
import com.platform.module.analytics.service.EtlMonitorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * ETL 同步监控 Controller
 * <p>
 * 提供前端监控台所需的全部接口：
 *   GET  /analytics/etl/status        — 所有表同步状态
 *   GET  /analytics/etl/summary       — 概要统计（成功/失败/运行中数量）
 *   GET  /analytics/etl/history       — 某表同步历史
 *   GET  /analytics/etl/detail        — 某次同步步骤明细
 *   GET  /analytics/etl/recent-logs   — 最近N条步骤日志（实时监控）
 *   POST /analytics/etl/trigger       — 手动触发（全量或单表）
 */
@Slf4j
@RestController
@RequestMapping("/analytics/etl")
public class EtlMonitorController {

    @Autowired
    private EtlMonitorService etlMonitorService;

    /**
     * 获取全部ODS表同步状态列表
     * GET /api/analytics/etl/status
     */
    @GetMapping("/status")
    public Result<List<EtlSyncLog>> getAllStatus() {
        return Result.success("success", etlMonitorService.getAllSyncStatus());
    }

    /**
     * 概要统计（成功/失败/运行中/总数/成功率）
     * GET /api/analytics/etl/summary
     */
    @GetMapping("/summary")
    public Result<Map<String, Object>> getSummary() {
        return Result.success("success", etlMonitorService.getSyncSummary());
    }

    /**
     * 某表同步历史（最近N次）
     * GET /api/analytics/etl/history?tableName=ods_tb_stock&limit=10
     */
    @GetMapping("/history")
    public Result<List<EtlSyncLog>> getHistory(
            @RequestParam String tableName,
            @RequestParam(defaultValue = "20") int limit) {
        return Result.success("success", etlMonitorService.getSyncHistory(tableName, limit));
    }

    /**
     * 某次同步任务的步骤明细日志
     * GET /api/analytics/etl/detail?syncLogId=123
     */
    @GetMapping("/detail")
    public Result<List<EtlTaskDetail>> getDetail(@RequestParam Long syncLogId) {
        return Result.success("success", etlMonitorService.getTaskDetail(syncLogId));
    }

    /**
     * 最近N条实时步骤日志（轮询用）
     * GET /api/analytics/etl/recent-logs?limit=50
     */
    @GetMapping("/recent-logs")
    public Result<List<EtlTaskDetail>> getRecentLogs(
            @RequestParam(defaultValue = "50") int limit) {
        return Result.success("success", etlMonitorService.getRecentDetails(limit));
    }

    /**
     * 手动触发同步
     * POST /api/analytics/etl/trigger
     * Body: { "tableName": "all" | "ods_tb_stock" | ..., "operator": "admin" }
     */
    @PostMapping("/trigger")
    public Result<String> triggerSync(@RequestBody Map<String, String> body) {
        String tableName = body.getOrDefault("tableName", "all");
        String operator  = body.getOrDefault("operator", "manual");
        log.info("[ETL] Manual trigger: table={}, operator={}", tableName, operator);

        String msg;
        if ("all".equals(tableName)) {
            msg = etlMonitorService.triggerFullSync(operator);
        } else {
            msg = etlMonitorService.triggerTableSync(tableName, operator);
        }
        return Result.success(msg, null);
    }
}
