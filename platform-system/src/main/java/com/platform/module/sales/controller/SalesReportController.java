package com.platform.module.sales.controller;

import com.platform.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.*;

/**
 * 销售报表控制器
 *
 * @author platform
 * @since 2026-03-12
 */
@Slf4j
@RestController
@RequestMapping("/sales/report")
@RequiredArgsConstructor
@Tag(name = "销售报表", description = "销售数据统计分析报表接口")
public class SalesReportController {

    private final DataSource dataSource;

    @GetMapping("/summary")
    @Operation(summary = "销售汇总统计", description = "按时间范围统计销售金额、订单数量等汇总数据")
    public Result<Map<String, Object>> getSalesSummary(
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().withDayOfMonth(1);
        if (endDate == null) endDate = LocalDate.now();

        Map<String, Object> result = new LinkedHashMap<>();
        try (Connection conn = dataSource.getConnection()) {
            String sql = "SELECT COUNT(*) as orderCount, " +
                    "COALESCE(SUM(total_amount), 0) as totalAmount, " +
                    "COALESCE(AVG(total_amount), 0) as avgAmount, " +
                    "SUM(CASE WHEN status = 4 THEN 1 ELSE 0 END) as completedCount, " +
                    "SUM(CASE WHEN status = 9 THEN 1 ELSE 0 END) as cancelledCount " +
                    "FROM tb_sales_order WHERE order_date BETWEEN ? AND ? AND is_deleted = 0";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, startDate.toString());
                ps.setString(2, endDate.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        result.put("orderCount", rs.getLong("orderCount"));
                        result.put("totalAmount", rs.getBigDecimal("totalAmount"));
                        result.put("avgAmount", rs.getBigDecimal("avgAmount"));
                        result.put("completedCount", rs.getLong("completedCount"));
                        result.put("cancelledCount", rs.getLong("cancelledCount"));
                    }
                }
            }
            // 同比数据（上月或上年同期）
            result.put("startDate", startDate.toString());
            result.put("endDate", endDate.toString());
        } catch (Exception e) {
            log.error("获取销售汇总失败", e);
            result.put("orderCount", 0);
            result.put("totalAmount", BigDecimal.ZERO);
            result.put("avgAmount", BigDecimal.ZERO);
            result.put("completedCount", 0);
            result.put("cancelledCount", 0);
        }
        return Result.success("查询成功", result);
    }

    @GetMapping("/trend")
    @Operation(summary = "销售趋势分析", description = "按日/月统计销售趋势数据")
    public Result<Map<String, Object>> getSalesTrend(
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "统计粒度: day/month") @RequestParam(defaultValue = "day") String granularity) {
        if (startDate == null) startDate = LocalDate.now().minusDays(29);
        if (endDate == null) endDate = LocalDate.now();

        List<Map<String, Object>> items = new ArrayList<>();
        try (Connection conn = dataSource.getConnection()) {
            String dateFormat = "month".equals(granularity) ? "%Y-%m" : "%Y-%m-%d";
            String sql = "SELECT DATE_FORMAT(order_date, '" + dateFormat + "') as period, " +
                    "COUNT(*) as orderCount, COALESCE(SUM(total_amount), 0) as amount " +
                    "FROM tb_sales_order WHERE order_date BETWEEN ? AND ? AND is_deleted = 0 " +
                    "GROUP BY period ORDER BY period";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, startDate.toString());
                ps.setString(2, endDate.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> item = new LinkedHashMap<>();
                        item.put("period", rs.getString("period"));
                        item.put("orderCount", rs.getLong("orderCount"));
                        item.put("amount", rs.getBigDecimal("amount"));
                        items.add(item);
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取销售趋势失败", e);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("items", items);
        result.put("granularity", granularity);
        return Result.success("查询成功", result);
    }

    @GetMapping("/by-customer")
    @Operation(summary = "按客户销售排行", description = "统计各客户销售金额排行")
    public Result<List<Map<String, Object>>> getSalesByCustomer(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "10") int top) {
        if (startDate == null) startDate = LocalDate.now().withDayOfMonth(1);
        if (endDate == null) endDate = LocalDate.now();

        List<Map<String, Object>> items = new ArrayList<>();
        try (Connection conn = dataSource.getConnection()) {
            String sql = "SELECT customer_name, COUNT(*) as orderCount, " +
                    "COALESCE(SUM(total_amount), 0) as totalAmount " +
                    "FROM tb_sales_order WHERE order_date BETWEEN ? AND ? AND is_deleted = 0 " +
                    "GROUP BY customer_id, customer_name ORDER BY totalAmount DESC LIMIT ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, startDate.toString());
                ps.setString(2, endDate.toString());
                ps.setInt(3, top);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String, Object> item = new LinkedHashMap<>();
                        item.put("customerName", rs.getString("customer_name"));
                        item.put("orderCount", rs.getLong("orderCount"));
                        item.put("totalAmount", rs.getBigDecimal("totalAmount"));
                        items.add(item);
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取客户销售排行失败", e);
        }
        return Result.success("查询成功", items);
    }

    @GetMapping("/by-status")
    @Operation(summary = "订单状态分布", description = "统计各状态订单数量分布")
    public Result<List<Map<String, Object>>> getSalesByStatus(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().withDayOfMonth(1);
        if (endDate == null) endDate = LocalDate.now();

        List<Map<String, Object>> items = new ArrayList<>();
        String[] statusNames = {"草稿", "待审核", "已审核", "部分出库", "全部出库", "", "", "", "", "已取消"};
        try (Connection conn = dataSource.getConnection()) {
            String sql = "SELECT status, COUNT(*) as count FROM tb_sales_order " +
                    "WHERE order_date BETWEEN ? AND ? AND is_deleted = 0 GROUP BY status ORDER BY status";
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
            log.error("获取订单状态分布失败", e);
        }
        return Result.success("查询成功", items);
    }
}
