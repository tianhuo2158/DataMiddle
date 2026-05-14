package com.platform.module.finance.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Doris 销售数据服务
 * 从Doris数据库读取真实销售数据
 */
@Slf4j
@Service
public class DorisSalesDataService {

    @Autowired(required = false)
    @Qualifier("dorisJdbcTemplate")
    private JdbcTemplate dorisJdbc;

    private boolean isDorisAvailable() {
        return dorisJdbc != null;
    }

    /**
     * 获取指定日期的实际销售总额
     */
    public BigDecimal getDayActual(LocalDate date, String channelCode, String budgetGroup) {
        if (!isDorisAvailable()) {
            log.warn("Doris not available, returning zero");
            return BigDecimal.ZERO;
        }
        
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM hy_bi.tb_sales_actual WHERE sale_date = ?";
        List<Object> params = new ArrayList<>();
        params.add(date.toString());
        
        if (channelCode != null && !channelCode.isEmpty() && !"ALL".equals(channelCode)) {
            sql += " AND channel_code = ?";
            params.add(channelCode);
        }
        if (budgetGroup != null && !budgetGroup.isEmpty() && !"ALL".equals(budgetGroup)) {
            sql += " AND budget_group = ?";
            params.add(budgetGroup);
        }
        
        try {
            BigDecimal result = dorisJdbc.queryForObject(sql, BigDecimal.class, params.toArray());
            return result != null ? result : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("getDayActual error: {}", e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    /**
     * 获取日期范围内的实际销售总额
     */
    public BigDecimal getPeriodActual(LocalDate startDate, LocalDate endDate, 
            String channelCode, String budgetGroup) {
        if (!isDorisAvailable()) {
            return BigDecimal.ZERO;
        }
        
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM hy_bi.tb_sales_actual WHERE sale_date >= ? AND sale_date <= ?";
        List<Object> params = new ArrayList<>();
        params.add(startDate.toString());
        params.add(endDate.toString());
        
        if (channelCode != null && !channelCode.isEmpty() && !"ALL".equals(channelCode)) {
            sql += " AND channel_code = ?";
            params.add(channelCode);
        }
        if (budgetGroup != null && !budgetGroup.isEmpty() && !"ALL".equals(budgetGroup)) {
            sql += " AND budget_group = ?";
            params.add(budgetGroup);
        }
        
        try {
            BigDecimal result = dorisJdbc.queryForObject(sql, BigDecimal.class, params.toArray());
            return result != null ? result : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("getPeriodActual error: {}", e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    /**
     * 获取月度实际销售
     */
    public BigDecimal getMonthActual(String yearMonth, String channelCode, String budgetGroup) {
        if (!isDorisAvailable()) {
            return BigDecimal.ZERO;
        }
        
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM hy_bi.tb_sales_actual WHERE DATE_FORMAT(sale_date, '%Y-%m') = ?";
        List<Object> params = new ArrayList<>();
        params.add(yearMonth);
        
        if (channelCode != null && !channelCode.isEmpty() && !"ALL".equals(channelCode)) {
            sql += " AND channel_code = ?";
            params.add(channelCode);
        }
        if (budgetGroup != null && !budgetGroup.isEmpty() && !"ALL".equals(budgetGroup)) {
            sql += " AND budget_group = ?";
            params.add(budgetGroup);
        }
        
        try {
            BigDecimal result = dorisJdbc.queryForObject(sql, BigDecimal.class, params.toArray());
            return result != null ? result : BigDecimal.ZERO;
        } catch (Exception e) {
            log.error("getMonthActual error: {}", e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    /**
     * 获取日销售明细
     */
    public List<Map<String, Object>> getDailySales(LocalDate startDate, LocalDate endDate,
            String channelCode, String budgetGroup) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (!isDorisAvailable()) {
            return result;
        }
        
        String sql = "SELECT sale_date, SUM(amount) as total_amount, " +
                "SUM(quantity) as total_qty, COUNT(*) as record_count " +
                "FROM hy_bi.tb_sales_actual WHERE sale_date >= ? AND sale_date <= ?";
        List<Object> params = new ArrayList<>();
        params.add(startDate.toString());
        params.add(endDate.toString());
        
        if (channelCode != null && !channelCode.isEmpty() && !"ALL".equals(channelCode)) {
            sql += " AND channel_code = ?";
            params.add(channelCode);
        }
        if (budgetGroup != null && !budgetGroup.isEmpty() && !"ALL".equals(budgetGroup)) {
            sql += " AND budget_group = ?";
            params.add(budgetGroup);
        }
        
        sql += " GROUP BY sale_date ORDER BY sale_date";
        
        try {
            result = dorisJdbc.queryForList(sql, params.toArray());
        } catch (Exception e) {
            log.error("getDailySales error: {}", e.getMessage());
        }
        return result;
    }

    /**
     * 获取渠道销售排行
     */
    public List<Map<String, Object>> getChannelSales(LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (!isDorisAvailable()) {
            return result;
        }
        
        String sql = "SELECT channel_code, SUM(amount) as total_amount, " +
                "SUM(quantity) as total_qty, COUNT(*) as record_count " +
                "FROM hy_bi.tb_sales_actual WHERE sale_date >= ? AND sale_date <= ? " +
                "GROUP BY channel_code ORDER BY total_amount DESC";
        
        try {
            result = dorisJdbc.queryForList(sql, startDate.toString(), endDate.toString());
        } catch (Exception e) {
            log.error("getChannelSales error: {}", e.getMessage());
        }
        return result;
    }

    /**
     * 获取品类销售排行
     */
    public List<Map<String, Object>> getCategorySales(LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (!isDorisAvailable()) {
            return result;
        }
        
        String sql = "SELECT budget_group as category, SUM(amount) as total_amount, " +
                "SUM(quantity) as total_qty, COUNT(*) as record_count " +
                "FROM hy_bi.tb_sales_actual WHERE sale_date >= ? AND sale_date <= ? " +
                "GROUP BY budget_group ORDER BY total_amount DESC";
        
        try {
            result = dorisJdbc.queryForList(sql, startDate.toString(), endDate.toString());
        } catch (Exception e) {
            log.error("getCategorySales error: {}", e.getMessage());
        }
        return result;
    }

    /**
     * 获取SKU销售排行
     */
    public List<Map<String, Object>> getSkuSales(LocalDate startDate, LocalDate endDate, int limit) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (!isDorisAvailable()) {
            return result;
        }
        
        String sql = "SELECT sku_code, sku_name, SUM(amount) as total_amount, " +
                "SUM(quantity) as total_qty " +
                "FROM hy_bi.tb_sales_actual WHERE sale_date >= ? AND sale_date <= ? " +
                "GROUP BY sku_code, sku_name ORDER BY total_amount DESC LIMIT ?";
        
        try {
            result = dorisJdbc.queryForList(sql, startDate.toString(), endDate.toString(), limit);
        } catch (Exception e) {
            log.error("getSkuSales error: {}", e.getMessage());
        }
        return result;
    }

    /**
     * 按SKU分组获取实际销售数据
     * 统一处理sku_code格式（去除".0"后缀）
     */
    public List<Map<String, Object>> getSkuActualByPeriod(LocalDate startDate, LocalDate endDate, String budgetGroup) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (!isDorisAvailable()) {
            return result;
        }
        
        String sql = "SELECT " +
                "IF(sku_code LIKE '%.0', REPLACE(sku_code, '.0', ''), sku_code) AS sku_code, " +
                "SUM(amount) AS total_amount, SUM(quantity) AS total_qty " +
                "FROM hy_bi.tb_sales_actual WHERE sale_date >= ? AND sale_date <= ? " +
                "AND sku_code IS NOT NULL";
        List<Object> params = new ArrayList<>();
        params.add(startDate.toString());
        params.add(endDate.toString());
        
        if (budgetGroup != null && !budgetGroup.isEmpty() && !"ALL".equals(budgetGroup)) {
            sql += " AND budget_group = ?";
            params.add(budgetGroup);
        }
        
        sql += " GROUP BY IF(sku_code LIKE '%.0', REPLACE(sku_code, '.0', ''), sku_code) ORDER BY total_amount DESC";
        
        try {
            result = dorisJdbc.queryForList(sql, params.toArray());
        } catch (Exception e) {
            log.error("getSkuActualByPeriod error: {}", e.getMessage());
        }
        return result;
    }

    /**
     * 获取数据统计
     */
    public Map<String, Object> getDataStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        if (!isDorisAvailable()) {
            stats.put("dorisAvailable", false);
            return stats;
        }
        
        try {
            // Total count
            Long totalCount = dorisJdbc.queryForObject(
                "SELECT COUNT(*) FROM hy_bi.tb_sales_actual", Long.class);
            stats.put("totalRecords", totalCount);
            
            // Date range
            Map<String, Object> dateRange = dorisJdbc.queryForMap(
                "SELECT MIN(sale_date) as min_date, MAX(sale_date) as max_date FROM hy_bi.tb_sales_actual");
            stats.put("minDate", dateRange.get("min_date"));
            stats.put("maxDate", dateRange.get("max_date"));
            
            // Total amount
            BigDecimal totalAmount = dorisJdbc.queryForObject(
                "SELECT COALESCE(SUM(amount), 0) FROM hy_bi.tb_sales_actual", BigDecimal.class);
            stats.put("totalAmount", totalAmount);
            
            stats.put("dorisAvailable", true);
            
        } catch (Exception e) {
            log.error("getDataStats error: {}", e.getMessage());
            stats.put("dorisAvailable", false);
            stats.put("error", e.getMessage());
        }
        return stats;
    }

    /**
     * 检查数据是否可用
     */
    public boolean hasData() {
        if (!isDorisAvailable()) {
            return false;
        }
        try {
            Long count = dorisJdbc.queryForObject(
                "SELECT COUNT(*) FROM hy_bi.tb_sales_actual", Long.class);
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }
}
