package com.platform.module.production.controller;

import com.platform.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.*;

/**
 * 生产报表控制器
 *
 * @author platform
 * @since 2026-03-12
 */
@Slf4j
@RestController
@RequestMapping("/production/report")
@RequiredArgsConstructor
@Tag(name = "生产报表", description = "生产数据统计分析报表接口")
public class ProductionReportController {

    private final DataSource dataSource;

    @GetMapping("/summary")
    @Operation(summary = "生产汇总统计")
    public Result<Map<String, Object>> getProductionSummary(
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().withDayOfMonth(1);
        if (endDate == null) endDate = LocalDate.now();

        Map<String, Object> result = new LinkedHashMap<>();
        try (Connection conn = dataSource.getConnection()) {
            String sql = "SELECT COUNT(*) as orderCount, " +
                    "COALESCE(SUM(plan_qty), 0) as plannedQty, " +
                    "COALESCE(SUM(actual_qty), 0) as actualQty, " +
                    "COALESCE(SUM(qualified_qty), 0) as qualifiedQty, " +
                    "SUM(CASE WHEN status = 4 THEN 1 ELSE 0 END) as completedCount, " +
                    "SUM(CASE WHEN status = 5 THEN 1 ELSE 0 END) as cancelledCount " +
                    "FROM tb_production_order WHERE DATE(create_time) BETWEEN ? AND ? AND is_deleted = 0";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, startDate.toString());
                ps.setString(2, endDate.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        long actualQty = rs.getLong("actualQty");
                        long qualifiedQty = rs.getLong("qualifiedQty");
                        result.put("orderCount", rs.getLong("orderCount"));
                        result.put("plannedQty", rs.getLong("plannedQty"));
                        result.put("actualQty", actualQty);
                        result.put("qualifiedQty", qualifiedQty);
                        result.put("completedCount", rs.getLong("completedCount"));
                        result.put("cancelledCount", rs.getLong("cancelledCount"));
                        // 良品率
                        double qualifiedRate = actualQty > 0 ? (double) qualifiedQty / actualQty * 100 : 0;
                        result.put("qualifiedRate", Math.round(qualifiedRate * 100.0) / 100.0);
                    }
                }
            }
            result.put("startDate", startDate.toString());
            result.put("endDate", endDate.toString());
        } catch (Exception e) {
            log.error("获取生产汇总失败", e);
            result.put("orderCount", 0);
            result.put("plannedQty", 0);
            result.put("actualQty", 0);
            result.put("qualifiedQty", 0);
            result.put("completedCount", 0);
            result.put("cancelledCount", 0);
            result.put("qualifiedRate", 0.0);
        }
        return Result.success("查询成功", result);
    }

    @GetMapping("/trend")
    @Operation(summary = "生产趋势分析")
    public Result<Map<String, Object>> getProductionTrend(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "day") String granularity) {
        if (startDate == null) startDate = LocalDate.now().minusDays(29);
        if (endDate == null) endDate = LocalDate.now();

        List<Map<String, Object>> items = new ArrayList<>();
        try (Connection conn = dataSource.getConnection()) {
            String dateFormat = "month".equals(granularity) ? "%Y-%m" : "%Y-%m-%d";
            String sql = "SELECT DATE_FORMAT(create_time, '" + dateFormat + "') as period, " +
                    "COUNT(*) as orderCount, " +
                    "COALESCE(SUM(actual_qty), 0) as actualQty, " +
                    "COALESCE(SUM(qualified_qty), 0) as qualifiedQty " +
                    "FROM tb_production_order WHERE DATE(create_time) BETWEEN ? AND ? AND is_deleted = 0 " +
                    "GROUP BY period ORDER BY period";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, startDate.toString());
                ps.setString(2, endDate.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> item = new LinkedHashMap<>();
                        item.put("period", rs.getString("period"));
                        item.put("orderCount", rs.getLong("orderCount"));
                        item.put("actualQty", rs.getLong("actualQty"));
                        item.put("qualifiedQty", rs.getLong("qualifiedQty"));
                        items.add(item);
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取生产趋势失败", e);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("items", items);
        result.put("granularity", granularity);
        return Result.success("查询成功", result);
    }

    @GetMapping("/by-status")
    @Operation(summary = "工单状态分布")
    public Result<List<Map<String, Object>>> getProductionByStatus(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().withDayOfMonth(1);
        if (endDate == null) endDate = LocalDate.now();

        List<Map<String, Object>> items = new ArrayList<>();
        String[] statusNames = {"", "待审核", "待生产", "生产中", "已完成", "已取消"};
        try (Connection conn = dataSource.getConnection()) {
            String sql = "SELECT status, COUNT(*) as count FROM tb_production_order " +
                    "WHERE DATE(create_time) BETWEEN ? AND ? AND is_deleted = 0 GROUP BY status ORDER BY status";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, startDate.toString());
                ps.setString(2, endDate.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int status = rs.getInt("status");
                        Map<String, Object> item = new LinkedHashMap<>();
                        item.put("status", status);
                        item.put("statusName", status < statusNames.length ? statusNames[status] : "未知");
                        item.put("count", rs.getLong("count"));
                        items.add(item);
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取工单状态分布失败", e);
        }
        return Result.success("查询成功", items);
    }

    @GetMapping("/efficiency")
    @Operation(summary = "生产效率分析", description = "统计各工单的计划完成率、良品率等效率指标")
    public Result<Map<String, Object>> getProductionEfficiency(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().withDayOfMonth(1);
        if (endDate == null) endDate = LocalDate.now();

        Map<String, Object> result = new LinkedHashMap<>();
        try (Connection conn = dataSource.getConnection()) {
            String sql = "SELECT " +
                    "COUNT(*) as totalOrders, " +
                    "SUM(CASE WHEN status = 4 THEN 1 ELSE 0 END) as completedOrders, " +
                    "COALESCE(SUM(plan_qty), 0) as totalPlanned, " +
                    "COALESCE(SUM(actual_qty), 0) as totalActual, " +
                    "COALESCE(SUM(qualified_qty), 0) as totalQualified, " +
                    "COALESCE(SUM(CASE WHEN status = 4 AND actual_end_time <= plan_end_time THEN 1 ELSE 0 END), 0) as onTimeCount " +
                    "FROM tb_production_order WHERE DATE(create_time) BETWEEN ? AND ? AND is_deleted = 0";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, startDate.toString());
                ps.setString(2, endDate.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        long totalOrders = rs.getLong("totalOrders");
                        long completedOrders = rs.getLong("completedOrders");
                        long totalPlanned = rs.getLong("totalPlanned");
                        long totalActual = rs.getLong("totalActual");
                        long totalQualified = rs.getLong("totalQualified");
                        long onTimeCount = rs.getLong("onTimeCount");

                        result.put("totalOrders", totalOrders);
                        result.put("completedOrders", completedOrders);
                        result.put("completionRate", totalOrders > 0 ? Math.round((double) completedOrders / totalOrders * 10000) / 100.0 : 0);
                        result.put("totalPlanned", totalPlanned);
                        result.put("totalActual", totalActual);
                        result.put("outputRate", totalPlanned > 0 ? Math.round((double) totalActual / totalPlanned * 10000) / 100.0 : 0);
                        result.put("totalQualified", totalQualified);
                        result.put("qualifiedRate", totalActual > 0 ? Math.round((double) totalQualified / totalActual * 10000) / 100.0 : 0);
                        result.put("onTimeCount", onTimeCount);
                        result.put("onTimeRate", completedOrders > 0 ? Math.round((double) onTimeCount / completedOrders * 10000) / 100.0 : 0);
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取生产效率数据失败", e);
            result.put("totalOrders", 0);
            result.put("completedOrders", 0);
            result.put("completionRate", 0.0);
            result.put("qualifiedRate", 0.0);
            result.put("onTimeRate", 0.0);
        }
        return Result.success("查询成功", result);
    }
}
