package com.platform.module.system.controller;

import com.platform.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 数据大屏 - 聚合统计接口
 */
@Slf4j
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@Tag(name = "数据大屏", description = "大屏聚合统计数据接口")
public class DashboardController {

    private final JdbcTemplate jdbcTemplate;

    /**
     * 大屏核心 KPI 数据（一次性返回所有指标）
     */
    @Operation(summary = "获取大屏聚合数据")
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> data = new LinkedHashMap<>();

        // ===== 库存核心指标 =====
        // tb_stock 表：deleted 字段（0=正常）
        try {
            Map<String, Object> stockStats = new LinkedHashMap<>();
            Integer totalProducts = queryInt(
                "SELECT COUNT(DISTINCT product_id) FROM tb_stock WHERE deleted = 0");
            Integer totalQty = queryInt(
                "SELECT COALESCE(SUM(available_quantity), 0) FROM tb_stock WHERE deleted = 0");
            Integer alertCount = queryInt(
                "SELECT COUNT(*) FROM tb_stock s LEFT JOIN tb_stock_alert_rule r ON s.product_id = r.product_id " +
                "WHERE s.deleted = 0 AND r.deleted = 0 AND r.enabled = 1 AND s.available_quantity <= r.min_threshold");
            BigDecimal stockAmount = queryDecimal(
                "SELECT COALESCE(SUM(s.available_quantity * p.sale_price), 0) FROM tb_stock s " +
                "LEFT JOIN tb_product p ON s.product_id = p.id WHERE s.deleted = 0 AND p.deleted = 0");
            stockStats.put("totalProducts", totalProducts);
            stockStats.put("totalQuantity", totalQty);
            stockStats.put("alertCount", alertCount);
            stockStats.put("stockAmount", stockAmount);
            data.put("stock", stockStats);
        } catch (Exception e) {
            log.warn("Stock stats error: {}", e.getMessage());
            data.put("stock", defaultStockStats());
        }

        // ===== 采购核心指标 =====
        // purchase_order 表（无 deleted 字段，status: 1=待审核, 2=已审核, 3=部分收货, 4=全部收货/完成, 9=已取消）
        try {
            Map<String, Object> purchaseStats = new LinkedHashMap<>();
            Integer pendingOrders = queryInt(
                "SELECT COUNT(*) FROM purchase_order WHERE status IN (1, 2)");
            Integer totalOrdersThisMonth = queryInt(
                "SELECT COUNT(*) FROM purchase_order WHERE DATE_FORMAT(create_time,'%Y-%m') = DATE_FORMAT(NOW(),'%Y-%m')");
            BigDecimal totalAmountThisMonth = queryDecimal(
                "SELECT COALESCE(SUM(total_amount), 0) FROM purchase_order " +
                "WHERE DATE_FORMAT(create_time,'%Y-%m') = DATE_FORMAT(NOW(),'%Y-%m')");
            Integer completedOrders = queryInt(
                "SELECT COUNT(*) FROM purchase_order WHERE status = 4");
            purchaseStats.put("pendingOrders", pendingOrders);
            purchaseStats.put("totalOrdersThisMonth", totalOrdersThisMonth);
            purchaseStats.put("totalAmountThisMonth", totalAmountThisMonth);
            purchaseStats.put("completedOrders", completedOrders);
            data.put("purchase", purchaseStats);
        } catch (Exception e) {
            log.warn("Purchase stats error: {}", e.getMessage());
            data.put("purchase", defaultPurchaseStats());
        }

        // ===== 销售核心指标 =====
        // tb_sales_order 表：deleted 字段，status: 0=草稿 1=待审核 2=已审核 3=部分出库 4=全部出库 9=已取消
        try {
            Map<String, Object> salesStats = new LinkedHashMap<>();
            Integer totalOrdersThisMonth = queryInt(
                "SELECT COUNT(*) FROM tb_sales_order WHERE DATE_FORMAT(create_time,'%Y-%m') = DATE_FORMAT(NOW(),'%Y-%m') AND deleted = 0");
            BigDecimal totalAmountThisMonth = queryDecimal(
                "SELECT COALESCE(SUM(total_amount), 0) FROM tb_sales_order " +
                "WHERE DATE_FORMAT(create_time,'%Y-%m') = DATE_FORMAT(NOW(),'%Y-%m') AND deleted = 0");
            Integer pendingOrders = queryInt(
                "SELECT COUNT(*) FROM tb_sales_order WHERE status IN (1, 2) AND deleted = 0");
            Integer completedOrders = queryInt(
                "SELECT COUNT(*) FROM tb_sales_order WHERE status = 4 AND deleted = 0");
            salesStats.put("totalOrdersThisMonth", totalOrdersThisMonth);
            salesStats.put("totalAmountThisMonth", totalAmountThisMonth);
            salesStats.put("pendingOrders", pendingOrders);
            salesStats.put("completedOrders", completedOrders);
            data.put("sales", salesStats);
        } catch (Exception e) {
            log.warn("Sales stats error: {}", e.getMessage());
            data.put("sales", defaultSalesStats());
        }

        // ===== 生产核心指标 =====
        // tb_production_order 表：is_deleted 字段，status: 1=待审核 2=待生产 3=生产中 4=已完成 5=已取消
        try {
            Map<String, Object> productionStats = new LinkedHashMap<>();
            Integer totalOrdersThisMonth = queryInt(
                "SELECT COUNT(*) FROM tb_production_order WHERE DATE_FORMAT(create_time,'%Y-%m') = DATE_FORMAT(NOW(),'%Y-%m') AND is_deleted = 0");
            Integer inProgressOrders = queryInt(
                "SELECT COUNT(*) FROM tb_production_order WHERE status = 3 AND is_deleted = 0");
            Integer completedOrders = queryInt(
                "SELECT COUNT(*) FROM tb_production_order WHERE status = 4 AND is_deleted = 0");
            BigDecimal totalPlanQty = queryDecimal(
                "SELECT COALESCE(SUM(plan_qty), 0) FROM tb_production_order " +
                "WHERE DATE_FORMAT(create_time,'%Y-%m') = DATE_FORMAT(NOW(),'%Y-%m') AND is_deleted = 0");
            BigDecimal totalActualQty = queryDecimal(
                "SELECT COALESCE(SUM(actual_qty), 0) FROM tb_production_order " +
                "WHERE DATE_FORMAT(create_time,'%Y-%m') = DATE_FORMAT(NOW(),'%Y-%m') AND is_deleted = 0");
            BigDecimal totalQualifiedQty = queryDecimal(
                "SELECT COALESCE(SUM(qualified_qty), 0) FROM tb_production_order " +
                "WHERE DATE_FORMAT(create_time,'%Y-%m') = DATE_FORMAT(NOW(),'%Y-%m') AND is_deleted = 0");
            // 良品率 = 合格数 / 实际数
            double qualifiedRate = 0.0;
            if (totalActualQty.compareTo(BigDecimal.ZERO) > 0) {
                qualifiedRate = totalQualifiedQty.divide(totalActualQty, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
            }
            productionStats.put("totalOrdersThisMonth", totalOrdersThisMonth);
            productionStats.put("inProgressOrders", inProgressOrders);
            productionStats.put("completedOrders", completedOrders);
            productionStats.put("totalPlanQty", totalPlanQty);
            productionStats.put("totalActualQty", totalActualQty);
            productionStats.put("qualifiedRate", Math.round(qualifiedRate * 10.0) / 10.0);
            data.put("production", productionStats);
        } catch (Exception e) {
            log.warn("Production stats error: {}", e.getMessage());
            data.put("production", defaultProductionStats());
        }

        // ===== 商城订单指标 =====
        // mall_order 表：deleted 字段，status: PENDING/PAID/SHIPPED/COMPLETED/CANCELLED
        try {
            Map<String, Object> mallStats = new LinkedHashMap<>();
            Integer todayOrders = queryInt(
                "SELECT COUNT(*) FROM mall_order WHERE DATE(create_time) = CURDATE() AND deleted = 0");
            BigDecimal todayAmount = queryDecimal(
                "SELECT COALESCE(SUM(pay_amount), 0) FROM mall_order WHERE DATE(create_time) = CURDATE() AND deleted = 0");
            Integer pendingPay = queryInt(
                "SELECT COUNT(*) FROM mall_order WHERE status = 'PENDING' AND deleted = 0");
            Integer pendingShip = queryInt(
                "SELECT COUNT(*) FROM mall_order WHERE status = 'PAID' AND deleted = 0");
            Integer monthOrders = queryInt(
                "SELECT COUNT(*) FROM mall_order WHERE DATE_FORMAT(create_time,'%Y-%m') = DATE_FORMAT(NOW(),'%Y-%m') AND deleted = 0");
            BigDecimal monthAmount = queryDecimal(
                "SELECT COALESCE(SUM(pay_amount), 0) FROM mall_order " +
                "WHERE DATE_FORMAT(create_time,'%Y-%m') = DATE_FORMAT(NOW(),'%Y-%m') AND deleted = 0");
            mallStats.put("todayOrders", todayOrders);
            mallStats.put("todayAmount", todayAmount);
            mallStats.put("pendingPay", pendingPay);
            mallStats.put("pendingShip", pendingShip);
            mallStats.put("monthOrders", monthOrders);
            mallStats.put("monthAmount", monthAmount);
            data.put("mall", mallStats);
        } catch (Exception e) {
            log.warn("Mall stats error: {}", e.getMessage());
            data.put("mall", defaultMallStats());
        }

        // ===== 会员指标 =====
        try {
            Map<String, Object> memberStats = new LinkedHashMap<>();
            Integer totalMembers = queryInt(
                "SELECT COUNT(*) FROM mall_member WHERE deleted = 0");
            Integer newMembersThisMonth = queryInt(
                "SELECT COUNT(*) FROM mall_member WHERE DATE_FORMAT(create_time,'%Y-%m') = DATE_FORMAT(NOW(),'%Y-%m') AND deleted = 0");
            memberStats.put("totalMembers", totalMembers);
            memberStats.put("newMembersThisMonth", newMembersThisMonth);
            data.put("member", memberStats);
        } catch (Exception e) {
            log.warn("Member stats error: {}", e.getMessage());
            data.put("member", Map.of("totalMembers", 0, "newMembersThisMonth", 0));
        }

        // ===== 近7天销售趋势（tb_sales_order，按 order_date 或 create_time）=====
        try {
            List<Map<String, Object>> trend = new ArrayList<>();
            for (int i = 6; i >= 0; i--) {
                LocalDate d = LocalDate.now().minusDays(i);
                String ds = d.format(DateTimeFormatter.ofPattern("MM-dd"));
                Integer cnt = queryInt(
                    "SELECT COUNT(*) FROM tb_sales_order WHERE DATE(order_date) = ? AND deleted = 0", d.toString());
                BigDecimal amt = queryDecimal(
                    "SELECT COALESCE(SUM(total_amount), 0) FROM tb_sales_order WHERE DATE(order_date) = ? AND deleted = 0", d.toString());
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("date", ds);
                item.put("count", cnt);
                item.put("amount", amt);
                trend.add(item);
            }
            data.put("salesTrend", trend);
        } catch (Exception e) {
            log.warn("Sales trend error: {}", e.getMessage());
            data.put("salesTrend", List.of());
        }

        // ===== 近7天商城订单趋势 =====
        try {
            List<Map<String, Object>> mallTrend = new ArrayList<>();
            for (int i = 6; i >= 0; i--) {
                LocalDate d = LocalDate.now().minusDays(i);
                String ds = d.format(DateTimeFormatter.ofPattern("MM-dd"));
                Integer cnt = queryInt(
                    "SELECT COUNT(*) FROM mall_order WHERE DATE(create_time) = ? AND deleted = 0", d.toString());
                BigDecimal amt = queryDecimal(
                    "SELECT COALESCE(SUM(pay_amount), 0) FROM mall_order WHERE DATE(create_time) = ? AND deleted = 0", d.toString());
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("date", ds);
                item.put("count", cnt);
                item.put("amount", amt);
                mallTrend.add(item);
            }
            data.put("mallTrend", mallTrend);
        } catch (Exception e) {
            log.warn("Mall trend error: {}", e.getMessage());
            data.put("mallTrend", List.of());
        }

        // ===== 近7天生产趋势 =====
        try {
            List<Map<String, Object>> productionTrend = new ArrayList<>();
            for (int i = 6; i >= 0; i--) {
                LocalDate d = LocalDate.now().minusDays(i);
                String ds = d.format(DateTimeFormatter.ofPattern("MM-dd"));
                Integer cnt = queryInt(
                    "SELECT COUNT(*) FROM tb_production_order WHERE DATE(create_time) = ? AND is_deleted = 0", d.toString());
                BigDecimal qty = queryDecimal(
                    "SELECT COALESCE(SUM(actual_qty), 0) FROM tb_production_order WHERE DATE(create_time) = ? AND is_deleted = 0", d.toString());
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("date", ds);
                item.put("count", cnt);
                item.put("qty", qty);
                productionTrend.add(item);
            }
            data.put("productionTrend", productionTrend);
        } catch (Exception e) {
            log.warn("Production trend error: {}", e.getMessage());
            data.put("productionTrend", List.of());
        }

        // ===== 商品分类分布（Top 5，tb_product 用 deleted 字段）=====
        try {
            List<Map<String, Object>> categories = jdbcTemplate.queryForList(
                "SELECT c.category_name AS name, COUNT(p.id) AS value " +
                "FROM tb_product p LEFT JOIN tb_product_category c ON p.category_id = c.id " +
                "WHERE p.deleted = 0 GROUP BY p.category_id, c.category_name ORDER BY value DESC LIMIT 5");
            data.put("productCategories", categories);
        } catch (Exception e) {
            log.warn("Product categories error: {}", e.getMessage());
            data.put("productCategories", List.of());
        }

        // ===== 库存预警Top5 =====
        try {
            List<Map<String, Object>> alertStocks = jdbcTemplate.queryForList(
                "SELECT p.product_name AS productName, s.available_quantity AS availableQty, " +
                "r.min_threshold AS minThreshold, w.warehouse_name AS warehouseName " +
                "FROM tb_stock s " +
                "LEFT JOIN tb_product p ON s.product_id = p.id " +
                "LEFT JOIN tb_stock_alert_rule r ON s.product_id = r.product_id " +
                "LEFT JOIN tb_warehouse w ON s.warehouse_id = w.id " +
                "WHERE s.deleted = 0 AND r.deleted = 0 AND r.enabled = 1 " +
                "AND s.available_quantity <= r.min_threshold " +
                "ORDER BY s.available_quantity ASC LIMIT 5");
            data.put("alertStocks", alertStocks);
        } catch (Exception e) {
            log.warn("Alert stocks error: {}", e.getMessage());
            data.put("alertStocks", List.of());
        }

        // ===== 采购订单状态分布（purchase_order，无 deleted 字段）=====
        try {
            List<Map<String, Object>> purchaseStatus = jdbcTemplate.queryForList(
                "SELECT status, COUNT(*) AS count FROM purchase_order GROUP BY status ORDER BY status");
            List<Map<String, Object>> formatted = new ArrayList<>();
            Map<Integer, String> statusMap = new HashMap<>();
            statusMap.put(0, "草稿"); statusMap.put(1, "待审核"); statusMap.put(2, "已审核");
            statusMap.put(3, "部分收货"); statusMap.put(4, "全部收货"); statusMap.put(9, "已取消");
            for (Map<String, Object> row : purchaseStatus) {
                int s = ((Number) row.get("status")).intValue();
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", statusMap.getOrDefault(s, "状态" + s));
                item.put("value", row.get("count"));
                formatted.add(item);
            }
            data.put("purchaseStatusDist", formatted);
        } catch (Exception e) {
            log.warn("Purchase status dist error: {}", e.getMessage());
            data.put("purchaseStatusDist", List.of());
        }

        // ===== 供应商采购排行 Top5（purchase_order）=====
        try {
            List<Map<String, Object>> supplierRank = jdbcTemplate.queryForList(
                "SELECT supplier_name AS name, COUNT(*) AS orderCount, " +
                "COALESCE(SUM(total_amount), 0) AS amount " +
                "FROM purchase_order GROUP BY supplier_id, supplier_name " +
                "ORDER BY amount DESC LIMIT 5");
            // 计算百分比
            BigDecimal maxAmt = supplierRank.isEmpty() ? BigDecimal.ONE
                : new BigDecimal(supplierRank.get(0).get("amount").toString());
            if (maxAmt.compareTo(BigDecimal.ZERO) == 0) maxAmt = BigDecimal.ONE;
            List<Map<String, Object>> supplierBars = new ArrayList<>();
            for (Map<String, Object> row : supplierRank) {
                BigDecimal amt = new BigDecimal(row.get("amount").toString());
                int pct = amt.divide(maxAmt, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).intValue();
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", row.get("name"));
                item.put("val", "¥" + formatWan(amt));
                item.put("pct", pct);
                supplierBars.add(item);
            }
            data.put("supplierBars", supplierBars);
        } catch (Exception e) {
            log.warn("Supplier rank error: {}", e.getMessage());
            data.put("supplierBars", List.of());
        }

        return Result.success("获取成功", data);
    }

    // ===== 私有工具方法 =====
    private Integer queryInt(String sql, Object... args) {
        try {
            Integer result = args.length > 0
                ? jdbcTemplate.queryForObject(sql, Integer.class, args)
                : jdbcTemplate.queryForObject(sql, Integer.class);
            return result != null ? result : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    private BigDecimal queryDecimal(String sql, Object... args) {
        try {
            BigDecimal result = args.length > 0
                ? jdbcTemplate.queryForObject(sql, BigDecimal.class, args)
                : jdbcTemplate.queryForObject(sql, BigDecimal.class);
            return result != null ? result : BigDecimal.ZERO;
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private String formatWan(BigDecimal v) {
        if (v.compareTo(BigDecimal.valueOf(10000)) >= 0) {
            return v.divide(BigDecimal.valueOf(10000), 1, RoundingMode.HALF_UP) + "万";
        }
        return v.toPlainString();
    }

    private Map<String, Object> defaultStockStats() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalProducts", 0); m.put("totalQuantity", 0);
        m.put("alertCount", 0); m.put("stockAmount", BigDecimal.ZERO);
        return m;
    }

    private Map<String, Object> defaultPurchaseStats() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("pendingOrders", 0); m.put("totalOrdersThisMonth", 0);
        m.put("totalAmountThisMonth", BigDecimal.ZERO); m.put("completedOrders", 0);
        return m;
    }

    private Map<String, Object> defaultSalesStats() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalOrdersThisMonth", 0); m.put("totalAmountThisMonth", BigDecimal.ZERO);
        m.put("pendingOrders", 0); m.put("completedOrders", 0);
        return m;
    }

    private Map<String, Object> defaultProductionStats() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalOrdersThisMonth", 0); m.put("inProgressOrders", 0);
        m.put("completedOrders", 0); m.put("totalPlanQty", BigDecimal.ZERO);
        m.put("totalActualQty", BigDecimal.ZERO); m.put("qualifiedRate", 0.0);
        return m;
    }

    private Map<String, Object> defaultMallStats() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("todayOrders", 0); m.put("todayAmount", BigDecimal.ZERO);
        m.put("pendingPay", 0); m.put("pendingShip", 0);
        m.put("monthOrders", 0); m.put("monthAmount", BigDecimal.ZERO);
        return m;
    }
}
