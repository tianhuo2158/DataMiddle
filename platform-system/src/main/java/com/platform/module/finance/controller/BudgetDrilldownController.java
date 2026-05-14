package com.platform.module.finance.controller;

import com.platform.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 预算穿透追踪 Controller
 * 财年：3月至次年2月（如2026财年 = 2026-03-01 ~ 2027-02-28）
 * 
 * 数据表：
 * - tb_budget_target: 预算目标表 (time_level: 1=年 2=季 3=月 4=周 5=天)
 * - tb_sales_record: 销售流水表（实际销售数据）
 * 
 * 目标计算策略：
 * - 如果有日粒度数据(time_level=5)，直接使用
 * - 如果没有，按比例从上级粒度计算：月度/当月天数 或 季度/当季天数
 */
@Slf4j
@RestController
@RequestMapping("/finance/budget-drilldown")
@Tag(name = "预算穿透追踪", description = "预算目标与实际销售的多维穿透分析")
public class BudgetDrilldownController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 财年配置：财年从3月开始（2026财年 = 2026-03-01 ~ 2027-02-28）
    private static final int FISCAL_YEAR_START_MONTH = 3; // 财年从3月起

    /**
     * 根据日期计算财年（3月起）
     * 如：2026-03-01 -> 2026财年
     *     2026-02-28 -> 2025财年
     */
    private int calcFiscalYear(LocalDate date) {
        return date.getMonthValue() >= FISCAL_YEAR_START_MONTH
            ? date.getYear()
            : date.getYear() - 1;
    }

    /**
     * 根据月份计算财年
     */
    private int calcFiscalYearByMonth(int month, int year) {
        return month >= FISCAL_YEAR_START_MONTH ? year : year - 1;
    }

    /**
     * 根据月份计算财季（Q1=3-5月, Q2=6-8月, Q3=9-11月, Q4=12-2月）
     */
    private int calcFiscalQuarter(int month) {
        if (month >= 3 && month <= 5) return 1;
        if (month >= 6 && month <= 8) return 2;
        if (month >= 9 && month <= 11) return 3;
        return 4; // 12, 1, 2
    }

    /**
     * 获取财季的起始和结束月份
     * Q1: 3-5, Q2: 6-8, Q3: 9-11, Q4: 12-2（Q4跨自然年，2月属于下一年）
     */
    private int[] getQuarterMonths(int quarter) {
        switch (quarter) {
            case 1: return new int[]{3, 5};
            case 2: return new int[]{6, 8};
            case 3: return new int[]{9, 11};
            case 4: return new int[]{12, 2}; // 12月当年，1-2月下一自然年
            default: return new int[]{3, 5};
        }
    }

    /**
     * 根据财年和财季获取数据库time_key格式（如 2026-Q1）
     */
    private String buildQuarterTimeKey(int fiscalYear, int quarter) {
        return fiscalYear + "-Q" + quarter;
    }

    // ══ 多维查询（前端 drilldown.vue 专用）═════════════════════════════════════
    @GetMapping("/multi-dim-query")
    @Operation(summary = "多维穿透查询", description = "前端drilldown页面专用接口，返回target/actual/rate/gap等")
    public Result<Map<String, Object>> multiDimQuery(
            @RequestParam(required = false) Integer timeLevel,
            @RequestParam(required = false) String timeKey,
            @RequestParam(required = false) String channelCode,
            @RequestParam(required = false) String budgetGroup,
            @RequestParam(required = false) String skuCode,
            @RequestParam(required = false, defaultValue = "false") Boolean drillChildren,
            @RequestParam(required = false, defaultValue = "false") Boolean includeTrend) {
        try {
            LocalDate today = LocalDate.now();
            // 默认查询年度汇总
            if (timeLevel == null) timeLevel = 1;

            // 从 timeKey 解析财年：优先使用 timeKey 中的年份，fallback 到当前财年
            // timeKey 格式举例：'2024'(年), '2024-Q2'(季), '2024-05'(月), '2024-03-15'(日)
            int fiscalYear;
            if (timeKey != null && !timeKey.isEmpty()) {
                try {
                    fiscalYear = Integer.parseInt(timeKey.substring(0, 4));
                } catch (NumberFormatException e) {
                    fiscalYear = calcFiscalYear(today);
                }
            } else {
                fiscalYear = calcFiscalYear(today);
            }
            
            // 计算该时间粒度的目标
            BigDecimal target = BigDecimal.ZERO;
            String periodStart = "";
            String periodEnd = "";
            
            if (timeLevel == 1) {
                // 年度：财年3月起（2024财年 = 2024-03-01 ~ 2025-02-28）
                target = queryYearlyTarget(fiscalYear);
                periodStart = fiscalYear + "-03-01";
                periodEnd = (fiscalYear + 1) + "-02-28";
            } else if (timeLevel == 2) {
                // 季度：time_key格式为 {year}-Q{n}（如 2024-Q1）
                int q;
                if (timeKey == null || timeKey.isEmpty()) {
                    q = calcFiscalQuarter(today.getMonthValue());
                    timeKey = buildQuarterTimeKey(fiscalYear, q);
                } else {
                    // 兼容纯 "Q1" 和 "2024-Q1" 两种格式
                    String qPart = timeKey.contains("-Q") ? timeKey.substring(timeKey.indexOf("-Q") + 1) : timeKey;
                    q = Integer.parseInt(qPart.replace("Q", ""));
                    // 保留 timeKey 原始值，不用 fiscalYear 覆盖
                    if (!timeKey.contains("-Q")) timeKey = buildQuarterTimeKey(fiscalYear, q);
                }
                target = queryQuarterlyTarget(fiscalYear, q);
                int[] months = getQuarterMonths(q);
                int startY = fiscalYear;
                int endY = (q == 4) ? fiscalYear + 1 : fiscalYear;
                periodStart = String.format("%04d-%02d-01", startY, months[0]);
                periodEnd = String.format("%04d-%02d-28", endY, months[1]);
            } else if (timeLevel == 3) {
                // 月度：time_key格式为 yyyy-MM（如 2024-05）
                if (timeKey == null || timeKey.isEmpty()) {
                    timeKey = String.format("%04d-%02d", today.getYear(), today.getMonthValue());
                }
                target = queryMonthlyTarget(fiscalYear, Integer.parseInt(timeKey.substring(5)));
                periodStart = timeKey + "-01";
                periodEnd = timeKey + "-31";
            } else if (timeLevel == 5) {
                // 日粒度
                if (timeKey == null || timeKey.isEmpty()) {
                    timeKey = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                }
                target = queryTargetByDate(fiscalYear, LocalDate.parse(timeKey));
                periodStart = timeKey;
                periodEnd = timeKey;
            }
            
            // 计算实际金额
            log.info("multi-dim-query: fiscalYear={}, timeLevel={}, timeKey={}", fiscalYear, timeLevel, timeKey);
            BigDecimal actual = calculateActual(timeKey, timeLevel, fiscalYear, channelCode, budgetGroup, skuCode);
            log.info("multi-dim-query: actual={}", actual);
            
            // 计算缺口
            BigDecimal gap = actual.subtract(target);
            
            // 计算完成率
            double rate = calcRateValue(target, actual);
            
            // 计算时间进度
            double timeProgress = 0.0;
            double expectedRate = 0.0;
            try {
                LocalDate ps = LocalDate.parse(periodStart);
                LocalDate pe = LocalDate.parse(periodEnd);
                long totalDays = ChronoUnit.DAYS.between(ps, pe) + 1;
                long elapsedDays = ChronoUnit.DAYS.between(ps, today) + 1;
                if (elapsedDays < 0) elapsedDays = 0;
                if (totalDays > 0) {
                    timeProgress = (double) elapsedDays / totalDays;
                    expectedRate = timeProgress; // 期望完成率 = 时间进度
                }
            } catch (Exception ignored) {}
            
            // 计算节奏指数（完成率/时间进度）
            double paceIndex = 0.0;
            if (timeProgress > 0) {
                paceIndex = (rate / timeProgress) - 1;
            }
            
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("target", target);
            result.put("actual", actual);
            result.put("gap", gap);
            result.put("rate", rate);
            result.put("timeProgress", timeProgress);
            result.put("expectedRate", expectedRate);
            result.put("periodStart", periodStart);
            result.put("periodEnd", periodEnd);
            result.put("paceIndex", paceIndex);

            // 如果请求子节点，查询下钻子行
            if (drillChildren && timeLevel < 5) {
                int childLevel = timeLevel + 1;
                if (timeLevel == 3) childLevel = 5; // 月直接下钻到天

                String childSqlStr;
                List<Object> childParams = new ArrayList<>();

                // 解析维度参数（用于子行过滤）
                List<String> childChannelList = parseMultiValue(channelCode);
                List<String> childGroupList = normalizeCategoryList(parseMultiValue(budgetGroup));
                boolean childHasBoth = !childChannelList.isEmpty() && !childGroupList.isEmpty();

                // 构建维度过滤片段（品类/渠道）
                // hasBoth时子行也用汇总行，后面通过比例估算（保持与父节点一致）
                String dimFilter;
                List<Object> dimParams = new ArrayList<>();
                if (childHasBoth) {
                    dimFilter = " AND channel_code IS NULL AND budget_group IS NULL";
                } else if (!childChannelList.isEmpty()) {
                    if (childChannelList.size() == 1) {
                        dimFilter = " AND channel_code=? AND budget_group IS NULL";
                        dimParams.add(childChannelList.get(0));
                    } else {
                        dimFilter = " AND channel_code IN (" +
                            String.join(",", childChannelList.stream().map(c -> "?").collect(java.util.stream.Collectors.toList())) +
                            ") AND budget_group IS NULL";
                        dimParams.addAll(childChannelList);
                    }
                } else if (!childGroupList.isEmpty()) {
                    if (childGroupList.size() == 1) {
                        dimFilter = " AND channel_code IS NULL AND budget_group=?";
                        dimParams.add(childGroupList.get(0));
                    } else {
                        dimFilter = " AND channel_code IS NULL AND budget_group IN (" +
                            String.join(",", childGroupList.stream().map(c -> "?").collect(java.util.stream.Collectors.toList())) +
                            ")";
                        dimParams.addAll(childGroupList);
                    }
                } else {
                    dimFilter = " AND channel_code IS NULL AND budget_group IS NULL";
                }

                if (timeLevel == 1) {
                    // 年->季：查所有季度行（time_key格式 2024-Q1~2024-Q4）
                    childSqlStr = "SELECT time_key, period_start, period_end, SUM(target_amount) AS target_amount " +
                        "FROM tb_budget_target WHERE time_level=? AND fiscal_year=?" +
                        dimFilter +
                        " GROUP BY time_key, period_start, period_end ORDER BY time_key";
                    childParams.add(childLevel);
                    childParams.add(fiscalYear);
                    childParams.addAll(dimParams);
                } else if (timeLevel == 2) {
                    // 季->月：用 period_start BETWEEN 过滤该季度内的月份行
                    String qPart2 = timeKey.contains("-Q") ? timeKey.substring(timeKey.indexOf("-Q") + 1) : timeKey;
                    int q2 = Integer.parseInt(qPart2.replace("Q", ""));
                    int[] qm = getQuarterMonths(q2);
                    int startY2 = fiscalYear;
                    int endY2 = (q2 == 4) ? fiscalYear + 1 : fiscalYear;
                    String rangeStart = String.format("%04d-%02d-01", startY2, qm[0]);
                    String rangeEnd = String.format("%04d-%02d-28", endY2, qm[1]);
                    childSqlStr = "SELECT time_key, period_start, period_end, SUM(target_amount) AS target_amount " +
                        "FROM tb_budget_target WHERE time_level=? AND fiscal_year=?" +
                        dimFilter +
                        " AND period_start >= ? AND period_start <= ?" +
                        " GROUP BY time_key, period_start, period_end ORDER BY time_key";
                    childParams.add(childLevel);
                    childParams.add(fiscalYear);
                    childParams.addAll(dimParams);
                    childParams.add(rangeStart);
                    childParams.add(rangeEnd);
                } else if (timeLevel == 3) {
                    // 月->天：用 time_key LIKE '2024-04%' 过滤
                    childSqlStr = "SELECT time_key, period_start, period_end, SUM(target_amount) AS target_amount " +
                        "FROM tb_budget_target WHERE time_level=? AND fiscal_year=?" +
                        dimFilter +
                        " AND time_key LIKE ?" +
                        " GROUP BY time_key, period_start, period_end ORDER BY time_key";
                    childParams.add(childLevel);
                    childParams.add(fiscalYear);
                    childParams.addAll(dimParams);
                    childParams.add(timeKey + "%");
                } else {
                    childSqlStr = "SELECT time_key, period_start, period_end, SUM(target_amount) AS target_amount " +
                        "FROM tb_budget_target WHERE time_level=? AND fiscal_year=?" +
                        dimFilter +
                        " GROUP BY time_key, period_start, period_end ORDER BY time_key";
                    childParams.add(childLevel);
                    childParams.add(fiscalYear);
                    childParams.addAll(dimParams);
                }

                List<Map<String, Object>> childRows = jdbcTemplate.queryForList(childSqlStr, childParams.toArray());
                List<Map<String, Object>> children = new ArrayList<>();
                for (Map<String, Object> row : childRows) {
                    String ck = String.valueOf(row.get("time_key"));
                    BigDecimal ct = toBD(row.get("target_amount"));
                    BigDecimal ca = calculateActual(ck, childLevel, fiscalYear, channelCode, budgetGroup, skuCode);
                    BigDecimal cg = ca.subtract(ct);
                    double cr = calcRateValue(ct, ca);
                    boolean cf = isFuturePeriod(row.get("period_start"), today);
                    Map<String, Object> child = new LinkedHashMap<>();
                    child.put("timeKey", ck);
                    child.put("timeLevel", childLevel);
                    child.put("label", buildLabel(ck, childLevel));
                    child.put("periodStart", row.get("period_start"));
                    child.put("periodEnd", row.get("period_end"));
                    child.put("target", ct);
                    child.put("actual", ca);
                    child.put("gap", cg);
                    child.put("rate", cr);
                    child.put("isFuture", cf);
                    child.put("hasChild", childLevel < 5);
                    children.add(child);
                }
                result.put("children", children);
            }

            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("multi-dim-query error", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    // ══ 数据诊断接口
    @GetMapping("/debug-query")
    public Result<Map<String, Object>> debugQuery() {
        Map<String, Object> result = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        result.put("today", today.toString());
        result.put("calcFiscalYear", calcFiscalYear(today));
        
        // 检查数据库连接
        try {
            String dbName = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);
            result.put("currentDb", dbName);
        } catch (Exception e) {
            result.put("currentDbError", e.getMessage());
        }
        
        // 检查有哪些表
        try {
            List<Map<String, Object>> tables = jdbcTemplate.queryForList("SHOW TABLES LIKE '%sales%'");
            result.put("salesTables", tables);
        } catch (Exception e) {
            result.put("showTablesError", e.getMessage());
        }
        
        // 查询销售记录表
        try {
            List<Map<String, Object>> salesByYear = jdbcTemplate.queryForList(
                "SELECT fiscal_year, COUNT(*) as cnt, SUM(amount) as total FROM tb_sales_record GROUP BY fiscal_year ORDER BY fiscal_year");
            result.put("salesByYear", salesByYear);
            result.put("salesTableExists", true);
        } catch (Exception e) {
            result.put("salesTableExists", false);
            result.put("salesError", e.getMessage());
        }
        
        // 查询预算表
        try {
            List<Map<String, Object>> budgetByYear = jdbcTemplate.queryForList(
                "SELECT fiscal_year, time_level, COUNT(*) as cnt, SUM(target_amount) as total FROM tb_budget_target GROUP BY fiscal_year, time_level ORDER BY fiscal_year, time_level");
            result.put("budgetByYear", budgetByYear);
            result.put("budgetTableExists", true);
        } catch (Exception e) {
            result.put("budgetTableExists", false);
            result.put("budgetError", e.getMessage());
        }
        
        return Result.success("查询成功", result);
    }

    // ══ 今日快照 ══════════════════════════════════════════════════════════
    @GetMapping("/today-snapshot")
    @Operation(summary = "今日快照", description = "返回今日/本月/年度的目标与实际汇总（财年从3月开始）")
    public Result<Map<String, Object>> todaySnapshot() {
        try {
            LocalDate today = LocalDate.now();
            int currentFiscalYear = calcFiscalYear(today);
            int currentFiscalQuarter = calcFiscalQuarter(today.getMonthValue());
            int currentMonth = today.getMonthValue();
            
            // 财年起始日期（如2026-03-01）
            LocalDate fiscalYearStart = LocalDate.of(
                currentFiscalYear, FISCAL_YEAR_START_MONTH, 1);
            
            // 本季起始
            int[] quarterMonths = getQuarterMonths(currentFiscalQuarter);
            LocalDate quarterStart;
            if (currentFiscalQuarter == 4) {
                // Q4: 12月、1月、2月（跨自然年）
                // 12月在当年，1-2月在次年
                if (currentMonth == 12) {
                    quarterStart = LocalDate.of(currentFiscalYear, 12, 1);
                } else {
                    // 当前是1月或2月，季度从上一年12月1日起
                    quarterStart = LocalDate.of(currentFiscalYear, 12, 1);
                }
            } else {
                // Q1=3月, Q2=6月, Q3=9月
                quarterStart = LocalDate.of(currentFiscalYear, quarterMonths[0], 1);
            }
            
            // 本月起始
            LocalDate monthStart = today.withDayOfMonth(1);
            
            String todayStr = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String yearStartStr = fiscalYearStart.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String quarterStartStr = quarterStart.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String monthStartStr = monthStart.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            // ========== 目标计算（智能降级策略）==========
            
            // 今日目标
            BigDecimal todayTarget = queryTargetByDate(currentFiscalYear, today);
            if (todayTarget.compareTo(BigDecimal.ZERO) == 0) {
                // 没有日粒度数据，从月度按日均计算
                BigDecimal monthTarget = queryMonthlyTarget(currentFiscalYear, currentMonth);
                if (monthTarget.compareTo(BigDecimal.ZERO) > 0) {
                    int dayOfMonth = today.getDayOfMonth();
                    todayTarget = monthTarget.divide(BigDecimal.valueOf(dayOfMonth), 2, RoundingMode.HALF_UP);
                }
            }
            
            // 本月目标
            BigDecimal monthTarget = queryMonthlyTarget(currentFiscalYear, currentMonth);
            
            // 本季目标
            BigDecimal quarterTarget = queryQuarterlyTarget(currentFiscalYear, currentFiscalQuarter);
            
            // 年度目标
            BigDecimal yearTarget = queryYearlyTarget(currentFiscalYear);
            if (yearTarget.compareTo(BigDecimal.ZERO) == 0) {
                yearTarget = querySum(
                    "SELECT COALESCE(SUM(target_amount),0) FROM tb_budget_target " +
                    "WHERE time_level=1 AND fiscal_year=?", currentFiscalYear);
            }

            // ========== 实际数据（从销售流水表）==========
            
            // 今日实际
            BigDecimal todayActual = querySum(
                "SELECT COALESCE(SUM(amount),0) FROM tb_sales_record " +
                "WHERE fiscal_year=? AND sale_date=?", currentFiscalYear, todayStr);
            
            // 本月实际
            BigDecimal monthActual = querySum(
                "SELECT COALESCE(SUM(amount),0) FROM tb_sales_record " +
                "WHERE fiscal_year=? AND sale_date>=? AND sale_date<=?",
                currentFiscalYear, monthStartStr, todayStr);
            
            // 本季实际
            BigDecimal quarterActual = querySum(
                "SELECT COALESCE(SUM(amount),0) FROM tb_sales_record " +
                "WHERE fiscal_year=? AND sale_date>=? AND sale_date<=?",
                currentFiscalYear, quarterStartStr, todayStr);
            
            // 年度实际
            BigDecimal yearActual = querySum(
                "SELECT COALESCE(SUM(amount),0) FROM tb_sales_record " +
                "WHERE fiscal_year=? AND sale_date>=? AND sale_date<=?",
                currentFiscalYear, yearStartStr, todayStr);

            Map<String, Object> snap = new LinkedHashMap<>();
            snap.put("fiscalYear", currentFiscalYear);
            snap.put("fiscalQuarter", currentFiscalQuarter);
            snap.put("date", todayStr);
            snap.put("todayTarget", todayTarget);
            snap.put("todayActual", todayActual);
            snap.put("todayRate", calcRate(todayTarget, todayActual));
            snap.put("monthTarget", monthTarget);
            snap.put("monthActual", monthActual);
            snap.put("monthRate", calcRate(monthTarget, monthActual));
            snap.put("quarterTarget", quarterTarget);
            snap.put("quarterActual", quarterActual);
            snap.put("quarterRate", calcRate(quarterTarget, quarterActual));
            snap.put("yearTarget", yearTarget);
            snap.put("yearActual", yearActual);
            snap.put("yearRate", calcRate(yearTarget, yearActual));

            return Result.success("查询成功", snap);
        } catch (Exception e) {
            log.error("today-snapshot error", e);
            return Result.fail("获取快照失败：" + e.getMessage());
        }
    }

    /**
     * 查询日粒度目标
     */
    private BigDecimal queryTargetByDate(int fiscalYear, LocalDate date) {
        String dateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return querySum(
            "SELECT COALESCE(SUM(target_amount),0) FROM tb_budget_target " +
            "WHERE time_level=5 AND fiscal_year=? AND time_key=?",
            fiscalYear, dateStr);
    }

    /**
     * 查询月度目标（只取总目标行，避免重复累加）
     */
    private BigDecimal queryMonthlyTarget(int fiscalYear, int month) {
        String monthKey = fiscalYear + "-" + String.format("%02d", month);
        // 月粒度总目标行（无渠道、无品类）
        BigDecimal monthTotal = querySum(
            "SELECT COALESCE(SUM(target_amount),0) FROM tb_budget_target " +
            "WHERE time_level=3 AND fiscal_year=? AND time_key=? AND channel_code IS NULL AND budget_group IS NULL",
            fiscalYear, monthKey);
        if (monthTotal.compareTo(BigDecimal.ZERO) > 0) {
            return monthTotal;
        }
        // 兜底：日粒度无渠道无品类汇总
        return querySum(
            "SELECT COALESCE(SUM(target_amount),0) FROM tb_budget_target " +
            "WHERE time_level=5 AND fiscal_year=? AND time_key LIKE ? AND channel_code IS NULL AND budget_group IS NULL",
            fiscalYear, monthKey + "%");
    }

    /**
     * 查询季度目标（只取总目标行，避免重复累加）
     * 先尝试季粒度行（time_key格式：2026-Q1 或 Q1），再降级到月粒度汇总
     */
    private BigDecimal queryQuarterlyTarget(int fiscalYear, int quarter) {
        // 先尝试季粒度总目标行（支持两种格式：2026-Q1 和 Q1）
        String quarterKeyFull = buildQuarterTimeKey(fiscalYear, quarter); // "2026-Q1"
        String quarterKeyShort = "Q" + quarter; // "Q1"
        BigDecimal qTotal = querySum(
            "SELECT COALESCE(SUM(target_amount),0) FROM tb_budget_target " +
            "WHERE time_level=2 AND fiscal_year=? AND (time_key=? OR time_key=?) AND channel_code IS NULL AND budget_group IS NULL",
            fiscalYear, quarterKeyFull, quarterKeyShort);
        if (qTotal.compareTo(BigDecimal.ZERO) > 0) {
            return qTotal;
        }
        // 兜底：月粒度总目标行汇总
        // Q1=3-5月(当年), Q2=6-8月(当年), Q3=9-11月(当年), Q4=12月(当年)+1-2月(次年)
        int[] months = getQuarterMonths(quarter);
        BigDecimal monthlyTotal = BigDecimal.ZERO;
        if (quarter == 4) {
            // Q4特殊：12月是当年，1-2月是次年
            // 12月
            String dec = fiscalYear + "-12";
            monthlyTotal = monthlyTotal.add(querySum(
                "SELECT COALESCE(SUM(target_amount),0) FROM tb_budget_target " +
                "WHERE time_level=3 AND fiscal_year=? AND time_key=? AND channel_code IS NULL AND budget_group IS NULL",
                fiscalYear, dec));
            // 1月、2月（次年，fiscal_year也是下一年）
            for (int m = 1; m <= 2; m++) {
                String monthKey = (fiscalYear + 1) + "-" + String.format("%02d", m);
                monthlyTotal = monthlyTotal.add(querySum(
                    "SELECT COALESCE(SUM(target_amount),0) FROM tb_budget_target " +
                    "WHERE time_level=3 AND (fiscal_year=? OR fiscal_year=?) AND time_key=? AND channel_code IS NULL AND budget_group IS NULL",
                    fiscalYear, fiscalYear + 1, monthKey));
            }
        } else {
            // Q1-Q3：月份都在当年
            for (int m = months[0]; m <= months[1]; m++) {
                String monthKey = fiscalYear + "-" + String.format("%02d", m);
                monthlyTotal = monthlyTotal.add(querySum(
                    "SELECT COALESCE(SUM(target_amount),0) FROM tb_budget_target " +
                    "WHERE time_level=3 AND fiscal_year=? AND time_key=? AND channel_code IS NULL AND budget_group IS NULL",
                    fiscalYear, monthKey));
            }
        }
        return monthlyTotal;
    }

    /**
     * 查询年度目标
     * 只取总目标行（channel_code IS NULL AND budget_group IS NULL），避免重复累加
     */
    private BigDecimal queryYearlyTarget(int fiscalYear) {
        // 直接查年粒度总目标行（无渠道、无品类过滤的汇总行）
        BigDecimal yearTotal = querySum(
            "SELECT COALESCE(SUM(target_amount),0) FROM tb_budget_target " +
            "WHERE time_level=1 AND fiscal_year=? AND channel_code IS NULL AND budget_group IS NULL",
            fiscalYear);
        if (yearTotal.compareTo(BigDecimal.ZERO) > 0) {
            return yearTotal;
        }
        // 兜底：月粒度总目标行汇总
        return querySum(
            "SELECT COALESCE(SUM(target_amount),0) FROM tb_budget_target " +
            "WHERE time_level=3 AND fiscal_year=? AND channel_code IS NULL AND budget_group IS NULL",
            fiscalYear);
    }

    // ══ 穿透下钻 ══════════════════════════════════════════════════════════
    @GetMapping("/drilldown")
    @Operation(summary = "穿透下钻", description = "timeLevel: 1=年 2=季 3=月 4=周 5=天")
    public Result<List<Map<String, Object>>> drilldown(
            @RequestParam(defaultValue = "2") int timeLevel,
            @RequestParam(defaultValue = "2026") String parentKey,
            @RequestParam(required = false) String channelCode,
            @RequestParam(required = false) String budgetGroup,
            @RequestParam(required = false) Integer fiscalYear) {
        try {
            // 如果未指定财年，使用当前财年
            if (fiscalYear == null) {
                fiscalYear = calcFiscalYear(LocalDate.now());
            }
            
            LocalDate today = LocalDate.now();
            List<Map<String, Object>> result = new ArrayList<>();

            // 确定查询 tb_budget_target 时使用哪个维度过滤
            // 策略：当 channelCode 和 budgetGroup 同时存在时，优先用无过滤的汇总行拿时间轴，
            //        再通过渠道占比×品类占比估算交叉 target，避免数据库缺少交叉行导致 No Data
            List<String> channelList = parseMultiValue(channelCode);
            // tb_budget_target 里品类 code 也是粗粒度（gift/fresh/cooked/newprod），需要归约
            List<String> groupList = normalizeCategoryList(parseMultiValue(budgetGroup));
            boolean hasBoth = !channelList.isEmpty() && !groupList.isEmpty();

            StringBuilder sql = new StringBuilder(
                "SELECT time_key, period_start, period_end, SUM(target_amount) AS target_amount " +
                "FROM tb_budget_target WHERE time_level=? AND fiscal_year=?");
            List<Object> params = new ArrayList<>();
            params.add(timeLevel);
            params.add(fiscalYear);

            if (hasBoth) {
                // 两个维度都有：先用无维度的汇总行获取时间轴（防止交叉行缺失导致 No Data）
                sql.append(" AND channel_code IS NULL AND budget_group IS NULL");
            } else {
                // 渠道过滤（支持逗号分隔的多渠道，如 "ZY,DS"）
                if (!channelList.isEmpty()) {
                    if (channelList.size() == 1) {
                        sql.append(" AND channel_code=?");
                        params.add(channelList.get(0));
                    } else {
                        sql.append(" AND channel_code IN (");
                        sql.append(String.join(",", channelList.stream().map(c -> "?").collect(java.util.stream.Collectors.toList())));
                        sql.append(")");
                        params.addAll(channelList);
                    }
                }
                // 品类过滤（支持逗号分隔的多品类）
                if (!groupList.isEmpty()) {
                    if (groupList.size() == 1) {
                        sql.append(" AND budget_group=?");
                        params.add(groupList.get(0));
                    } else {
                        sql.append(" AND budget_group IN (");
                        sql.append(String.join(",", groupList.stream().map(c -> "?").collect(java.util.stream.Collectors.toList())));
                        sql.append(")");
                        params.addAll(groupList);
                    }
                }
            }

            sql.append(" GROUP BY time_key, period_start, period_end ORDER BY time_key");
            List<Map<String, Object>> rawRows = jdbcTemplate.queryForList(sql.toString(), params.toArray());

            // hasBoth 场景：预先计算渠道占比和品类占比，用于估算交叉 target
            double channelRatio = 1.0;
            double groupRatio = 1.0;
            if (hasBoth) {
                // 渠道占比 = 渠道年度目标 / 总年度目标
                BigDecimal totalYearTarget = querySum(
                    "SELECT COALESCE(SUM(target_amount),0) FROM tb_budget_target " +
                    "WHERE time_level=1 AND fiscal_year=? AND channel_code IS NULL AND budget_group IS NULL",
                    fiscalYear);
                if (totalYearTarget.compareTo(BigDecimal.ZERO) > 0) {
                    StringBuilder chSql = new StringBuilder(
                        "SELECT COALESCE(SUM(target_amount),0) FROM tb_budget_target " +
                        "WHERE time_level=1 AND fiscal_year=? AND budget_group IS NULL");
                    List<Object> chParams = new ArrayList<>();
                    chParams.add(fiscalYear);
                    if (channelList.size() == 1) {
                        chSql.append(" AND channel_code=?");
                        chParams.add(channelList.get(0));
                    } else {
                        chSql.append(" AND channel_code IN (");
                        chSql.append(String.join(",", channelList.stream().map(c -> "?").collect(java.util.stream.Collectors.toList())));
                        chSql.append(")");
                        chParams.addAll(channelList);
                    }
                    BigDecimal chTarget = querySum(chSql.toString(), chParams.toArray());
                    if (chTarget.compareTo(BigDecimal.ZERO) > 0) {
                        channelRatio = chTarget.divide(totalYearTarget, 6, RoundingMode.HALF_UP).doubleValue();
                    }

                    StringBuilder grpSql = new StringBuilder(
                        "SELECT COALESCE(SUM(target_amount),0) FROM tb_budget_target " +
                        "WHERE time_level=1 AND fiscal_year=? AND channel_code IS NULL");
                    List<Object> grpParams = new ArrayList<>();
                    grpParams.add(fiscalYear);
                    if (groupList.size() == 1) {
                        grpSql.append(" AND budget_group=?");
                        grpParams.add(groupList.get(0));
                    } else {
                        grpSql.append(" AND budget_group IN (");
                        grpSql.append(String.join(",", groupList.stream().map(c -> "?").collect(java.util.stream.Collectors.toList())));
                        grpSql.append(")");
                        grpParams.addAll(groupList);
                    }
                    BigDecimal grpTarget = querySum(grpSql.toString(), grpParams.toArray());
                    if (grpTarget.compareTo(BigDecimal.ZERO) > 0) {
                        groupRatio = grpTarget.divide(totalYearTarget, 6, RoundingMode.HALF_UP).doubleValue();
                    }
                }
            }
            final double finalChannelRatio = channelRatio;
            final double finalGroupRatio = groupRatio;

            for (Map<String, Object> row : rawRows) {
                String timeKey = String.valueOf(row.get("time_key"));
                BigDecimal baseTarget = toBD(row.get("target_amount"));

                // hasBoth 场景：target = 汇总目标 × 渠道占比 × 品类占比
                BigDecimal target = hasBoth
                    ? baseTarget.multiply(BigDecimal.valueOf(finalChannelRatio))
                               .multiply(BigDecimal.valueOf(finalGroupRatio))
                               .setScale(2, RoundingMode.HALF_UP)
                    : baseTarget;
                
                // 计算实际金额
                BigDecimal actual = calculateActual(timeKey, timeLevel, fiscalYear, channelCode, budgetGroup);
                BigDecimal gap = actual.subtract(target);
                double rate = calcRateValue(target, actual);
                boolean isFuture = isFuturePeriod(row.get("period_start"), today);

                Map<String, Object> r = new LinkedHashMap<>();
                r.put("timeKey", timeKey);
                r.put("label", buildLabel(timeKey, timeLevel));
                r.put("periodStart", row.get("period_start"));
                r.put("periodEnd", row.get("period_end"));
                r.put("target", target);
                r.put("actual", actual);
                r.put("gap", gap);
                r.put("rate", rate);
                r.put("isFuture", isFuture);
                r.put("hasChild", timeLevel < 5);
                result.add(r);
            }
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("drilldown error", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    // ══ 历史年销售实绩（直接查 tb_sales_record，不依赖 tb_budget_target）══════
    @GetMapping("/hist-sales")
    @Operation(summary = "历史年度销售实绩", description = "timeLevel: 1=年 2=季 3=月 4=周 5=日")
    public Result<List<Map<String, Object>>> histSales(
            @RequestParam int fiscalYear,
            @RequestParam(defaultValue = "3") int timeLevel,
            @RequestParam(required = false) String channelCode,
            @RequestParam(required = false) String budgetGroup) {
        try {
            List<String> chList = parseMultiValue(channelCode);
            List<String> grpList = normalizeCategoryList(parseMultiValue(budgetGroup));

            // 管理年范围：fiscalYear-04-01 ~ (fiscalYear+1)-03-31
            String dateStart = fiscalYear + "-04-01";
            String dateEnd   = (fiscalYear + 1) + "-03-31";

            StringBuilder sql = new StringBuilder();
            List<Object> params = new ArrayList<>();

            if (timeLevel == 3) {
                // 月粒度
                sql.append("SELECT DATE_FORMAT(sale_date,'%Y-%m') AS time_key, SUM(amount) AS actual, SUM(quantity) AS qty ")
                   .append("FROM tb_sales_record WHERE fiscal_year=? ");
                params.add(fiscalYear);
            } else if (timeLevel == 2) {
                // 季粒度：Q1=4-6月 Q2=7-9月 Q3=10-12月 Q4=1-3月(次年)
                sql.append("SELECT CASE ")
                   .append("WHEN MONTH(sale_date) BETWEEN 4 AND 6 THEN 'Q1' ")
                   .append("WHEN MONTH(sale_date) BETWEEN 7 AND 9 THEN 'Q2' ")
                   .append("WHEN MONTH(sale_date) BETWEEN 10 AND 12 THEN 'Q3' ")
                   .append("ELSE 'Q4' END AS time_key, SUM(amount) AS actual, SUM(quantity) AS qty ")
                   .append("FROM tb_sales_record WHERE fiscal_year=? ");
                params.add(fiscalYear);
            } else if (timeLevel == 4) {
                // 周粒度：按 YEARWEEK 分组，仅取管理年范围
                sql.append("SELECT YEARWEEK(sale_date,1) AS time_key, SUM(amount) AS actual, SUM(quantity) AS qty ")
                   .append("FROM tb_sales_record WHERE sale_date BETWEEN ? AND ? ");
                params.add(dateStart);
                params.add(dateEnd);
            } else if (timeLevel == 5) {
                // 日粒度
                sql.append("SELECT DATE_FORMAT(sale_date,'%Y-%m-%d') AS time_key, SUM(amount) AS actual, SUM(quantity) AS qty ")
                   .append("FROM tb_sales_record WHERE sale_date BETWEEN ? AND ? ");
                params.add(dateStart);
                params.add(dateEnd);
            } else {
                // 年粒度
                sql.append("SELECT ? AS time_key, SUM(amount) AS actual, SUM(quantity) AS qty ")
                   .append("FROM tb_sales_record WHERE fiscal_year=? ");
                params.add(String.valueOf(fiscalYear));
                params.add(fiscalYear);
            }

            // 渠道过滤
            if (!chList.isEmpty()) {
                if (chList.size() == 1) {
                    sql.append(" AND channel_code=?"); params.add(chList.get(0));
                } else {
                    sql.append(" AND channel_code IN (")
                       .append(String.join(",", chList.stream().map(c -> "?").collect(java.util.stream.Collectors.toList())))
                       .append(")");
                    params.addAll(chList);
                }
            }
            // 品类过滤
            if (!grpList.isEmpty()) {
                if (grpList.size() == 1) {
                    sql.append(" AND category=?"); params.add(grpList.get(0));
                } else {
                    sql.append(" AND category IN (")
                       .append(String.join(",", grpList.stream().map(c -> "?").collect(java.util.stream.Collectors.toList())))
                       .append(")");
                    params.addAll(grpList);
                }
            }

            // GROUP BY + ORDER BY
            if (timeLevel == 3) {
                sql.append(" GROUP BY DATE_FORMAT(sale_date,'%Y-%m') ORDER BY time_key");
            } else if (timeLevel == 2) {
                sql.append(" GROUP BY time_key ORDER BY FIELD(time_key,'Q1','Q2','Q3','Q4')");
            } else if (timeLevel == 4) {
                sql.append(" GROUP BY YEARWEEK(sale_date,1) ORDER BY time_key");
            } else if (timeLevel == 5) {
                sql.append(" GROUP BY DATE_FORMAT(sale_date,'%Y-%m-%d') ORDER BY time_key");
            }

            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql.toString(), params.toArray());

            // 计算总额用于百分比
            BigDecimal total = rows.stream()
                .map(r -> toBD(r.get("actual")))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            List<Map<String, Object>> result = new ArrayList<>();
            for (Map<String, Object> row : rows) {
                String timeKey = String.valueOf(row.get("time_key"));
                BigDecimal actual = toBD(row.get("actual"));
                double pct = total.compareTo(BigDecimal.ZERO) > 0
                    ? actual.divide(total, 4, RoundingMode.HALF_UP).doubleValue() * 100
                    : 0;
                // 生成友好标签
                String label = timeKey;
                if (timeLevel == 3 && timeKey.length() == 7) label = timeKey.substring(5) + "月";
                else if (timeLevel == 2) label = timeKey;   // Q1/Q2/Q3/Q4
                else if (timeLevel == 4) label = "W" + timeKey.substring(4); // 202401 -> W01
                else if (timeLevel == 5 && timeKey.length() == 10) label = timeKey.substring(5); // 2024-04-01 -> 04-01
                else if (timeLevel == 1) label = timeKey + "财年";

                Map<String, Object> r = new LinkedHashMap<>();
                r.put("timeKey", timeKey);
                r.put("label", label);
                r.put("actual", actual);
                r.put("qty", toBD(row.get("qty")).longValue());
                r.put("pct", Math.round(pct * 10.0) / 10.0);
                result.add(r);
            }
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("histSales error", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    // ══ 日趋势 ══════════════════════════════════════════════════════════════
    @GetMapping("/daily-trend")
    @Operation(summary = "日趋势折线图")
    public Result<Map<String, Object>> dailyTrend(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) String channelCode,
            @RequestParam(required = false) String budgetGroup) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            int fiscalYear = calcFiscalYear(start);
            
            // 预算目标（日粒度）
            StringBuilder targetSql = new StringBuilder(
                "SELECT time_key, SUM(target_amount) AS target " +
                "FROM tb_budget_target WHERE time_level=5 AND fiscal_year=? " +
                "AND time_key>=? AND time_key<=?");
            List<Object> targetParams = new ArrayList<>();
            targetParams.add(fiscalYear);
            targetParams.add(startDate);
            targetParams.add(endDate);
            if (channelCode != null && !channelCode.isEmpty()) {
                targetSql.append(" AND channel_code=?");
                targetParams.add(channelCode);
            }
            if (budgetGroup != null && !budgetGroup.isEmpty()) {
                targetSql.append(" AND budget_group=?");
                targetParams.add(budgetGroup);
            }
            targetSql.append(" GROUP BY time_key ORDER BY time_key");
            
            Map<String, BigDecimal> targetMap = new LinkedHashMap<>();
            jdbcTemplate.queryForList(targetSql.toString(), targetParams.toArray())
                .forEach(row -> targetMap.put(String.valueOf(row.get("time_key")), toBD(row.get("target"))));

            // 实际销售（日粒度）
            StringBuilder actualSql = new StringBuilder(
                "SELECT sale_date, SUM(amount) AS actual " +
                "FROM tb_sales_record WHERE fiscal_year=? " +
                "AND sale_date>=? AND sale_date<=?");
            List<Object> actualParams = new ArrayList<>();
            actualParams.add(fiscalYear);
            actualParams.add(startDate);
            actualParams.add(endDate);
            if (channelCode != null && !channelCode.isEmpty()) {
                actualSql.append(" AND channel_code=?");
                actualParams.add(channelCode);
            }
            actualSql.append(" GROUP BY sale_date ORDER BY sale_date");
            
            Map<String, BigDecimal> actualMap = new LinkedHashMap<>();
            jdbcTemplate.queryForList(actualSql.toString(), actualParams.toArray())
                .forEach(row -> actualMap.put(String.valueOf(row.get("sale_date")), toBD(row.get("actual"))));

            // 合并日期范围
            List<String> dates = new ArrayList<>();
            List<BigDecimal> targetLine = new ArrayList<>();
            List<BigDecimal> actualLine = new ArrayList<>();
            List<BigDecimal> cumTarget = new ArrayList<>();
            List<BigDecimal> cumActual = new ArrayList<>();
            
            LocalDate cursor = start;
            BigDecimal cumT = BigDecimal.ZERO, cumA = BigDecimal.ZERO;
            while (!cursor.isAfter(end)) {
                String dateKey = cursor.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                BigDecimal t = targetMap.getOrDefault(dateKey, BigDecimal.ZERO);
                BigDecimal a = actualMap.getOrDefault(dateKey, BigDecimal.ZERO);
                
                dates.add(dateKey.substring(5)); // MM-dd
                targetLine.add(t);
                actualLine.add(a);
                cumT = cumT.add(t);
                cumA = cumA.add(a);
                cumTarget.add(cumT);
                cumActual.add(cumA);
                
                cursor = cursor.plusDays(1);
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("dates", dates);
            result.put("targetLine", targetLine);
            result.put("actualLine", actualLine);
            result.put("cumulativeTarget", cumTarget);
            result.put("cumulativeActual", cumActual);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("daily-trend error", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    // ══ 渠道完成率排行 ════════════════════════════════════════════════════
    @GetMapping("/channel-ranking")
    @Operation(summary = "渠道完成率排行")
    public Result<List<Map<String, Object>>> channelRanking(
            @RequestParam(defaultValue = "ytd") String timeScope) {
        try {
            int fiscalYear = calcFiscalYear(LocalDate.now());
            LocalDate today = LocalDate.now();

            // 计算时间范围
            LocalDate startDate;
            if ("month".equals(timeScope)) {
                startDate = today.withDayOfMonth(1);
            } else if ("quarter".equals(timeScope)) {
                int fq = calcFiscalQuarter(today.getMonthValue());
                int[] qm = getQuarterMonths(fq);
                int startYear = (qm[0] > today.getMonthValue()) ? today.getYear() - 1 : today.getYear();
                startDate = LocalDate.of(startYear, qm[0], 1);
            } else {
                startDate = LocalDate.of(fiscalYear, FISCAL_YEAR_START_MONTH, 1);
            }
            String startStr = startDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String endStr = today.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            // 渠道名称映射
            Map<String, String> nameMap = new LinkedHashMap<>();
            try {
                jdbcTemplate.queryForList("SELECT channel_code, channel_name FROM tb_dim_channel")
                    .forEach(r -> nameMap.put(String.valueOf(r.get("channel_code")), String.valueOf(r.get("channel_name"))));
            } catch (Exception ignored) {}
            nameMap.putIfAbsent("KXL", "克西路店"); nameMap.putIfAbsent("BJL", "北京路店");
            nameMap.putIfAbsent("QNL", "青年路店"); nameMap.putIfAbsent("HBL", "河北路店");
            nameMap.putIfAbsent("NHL", "南湖店");   nameMap.putIfAbsent("DS",  "私域+抖音");
            nameMap.putIfAbsent("TM",  "天猫京东"); nameMap.putIfAbsent("ZY",  "直营门店");
            nameMap.putIfAbsent("TG",  "团购渠道");

            // 按渠道汇总年度目标（排除NULL、ALL、加盟门店JM、其他渠道QT）
            String sqlTarget = "SELECT channel_code, SUM(target_amount) AS target " +
                "FROM tb_budget_target WHERE fiscal_year=? AND time_level=1 " +
                "AND channel_code IS NOT NULL AND channel_code NOT IN ('ALL','JM','QT') AND budget_group IS NULL " +
                "GROUP BY channel_code ORDER BY target DESC";
            
            List<Map<String, Object>> targets = jdbcTemplate.queryForList(sqlTarget, fiscalYear);
            List<Map<String, Object>> result = new ArrayList<>();

            for (Map<String, Object> t : targets) {
                String code = String.valueOf(t.get("channel_code"));
                BigDecimal target = toBD(t.get("target"));
                
                // 按时间范围查实际（ytd/month/quarter）
                BigDecimal actual = querySum(
                    "SELECT COALESCE(SUM(amount),0) FROM tb_sales_record " +
                    "WHERE fiscal_year=? AND channel_code=? AND sale_date BETWEEN ? AND ?",
                    fiscalYear, code, startStr, endStr);
                
                // 按比例折算目标（时段目标 = 年度目标 × 经过天数/365）
                long elapsedDays = java.time.temporal.ChronoUnit.DAYS.between(startDate, today) + 1;
                BigDecimal scopeTarget = target.multiply(BigDecimal.valueOf(elapsedDays))
                    .divide(BigDecimal.valueOf(365), 2, RoundingMode.HALF_UP);
                double rate = calcRateValue(scopeTarget, actual);

                Map<String, Object> row = new LinkedHashMap<>();
                row.put("channelCode", code);
                row.put("channelName", nameMap.getOrDefault(code, code));
                row.put("target", scopeTarget);
                row.put("yearTarget", target);
                row.put("actual", actual);
                row.put("rate", rate);
                result.add(row);
            }
            result.sort((a, b) -> Double.compare((double) b.get("rate"), (double) a.get("rate")));
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("channel-ranking error", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    // ══ 品类完成率排行 ════════════════════════════════════════════════════
    @GetMapping("/category-ranking")
    @Operation(summary = "品类完成率排行")
    public Result<List<Map<String, Object>>> categoryRanking(
            @RequestParam(defaultValue = "ytd") String timeScope) {
        try {
            int fiscalYear = calcFiscalYear(LocalDate.now());
            
            String sqlTarget = "SELECT budget_group, SUM(target_amount) AS target " +
                "FROM tb_budget_target WHERE fiscal_year=? AND time_level=1 " +
                "AND budget_group IS NOT NULL GROUP BY budget_group ORDER BY target DESC";
            
            List<Map<String, Object>> targets = jdbcTemplate.queryForList(sqlTarget, fiscalYear);
            List<Map<String, Object>> result = new ArrayList<>();

            for (Map<String, Object> t : targets) {
                String group = String.valueOf(t.get("budget_group"));
                BigDecimal target = toBD(t.get("target"));
                
                // 品类对应category字段
                BigDecimal actual = querySum(
                    "SELECT COALESCE(SUM(amount),0) FROM tb_sales_record WHERE fiscal_year=? AND category=?",
                    fiscalYear, group);
                
                double rate = calcRateValue(target, actual);

                Map<String, Object> row = new LinkedHashMap<>();
                // group 字段统一返回中文品类名，与商品分类表同步
                row.put("group", CODE_TO_CATNAME.getOrDefault(group, group));
                row.put("groupCode", group);
                row.put("target", target);
                row.put("actual", actual);
                row.put("rate", rate);
                result.add(row);
            }
            result.sort((a, b) -> Double.compare((double) b.get("rate"), (double) a.get("rate")));
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("category-ranking error", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    // ══ 渠道×品类 矩阵 ═══════════════════════════════════════════════════
    @GetMapping("/matrix")
    @Operation(summary = "渠道×品类完成率矩阵")
    public Result<Map<String, Object>> matrix(
            @RequestParam(defaultValue = "ytd") String timeScope) {
        try {
            int fiscalYear = calcFiscalYear(LocalDate.now());
            LocalDate today = LocalDate.now();

            // 确定实际销售的时间范围
            LocalDate actualStart, actualEnd;
            if ("month".equals(timeScope)) {
                actualStart = today.withDayOfMonth(1);
                actualEnd = today;
            } else if ("quarter".equals(timeScope)) {
                int m = today.getMonthValue();
                // 财年季度（3月为Q1起点）
                int fq = (m >= 3 && m <= 5) ? 1 : (m >= 6 && m <= 8) ? 2 : (m >= 9 && m <= 11) ? 3 : 4;
                int[] qStart = {0, 3, 6, 9, 12};
                int startMonth = qStart[fq];
                int startYear = (startMonth > today.getMonthValue()) ? today.getYear() - 1 : today.getYear();
                actualStart = LocalDate.of(startYear, startMonth == 12 ? 12 : startMonth, 1);
                actualEnd = today;
            } else {
                // ytd 年累计（财年开始至今）
                int fyStartYear = today.getMonthValue() >= 3 ? today.getYear() : today.getYear() - 1;
                actualStart = LocalDate.of(fyStartYear, 3, 1);
                actualEnd = today;
            }

            // 查年度目标（time_level=1，年粒度，排除加盟门店JM和其他渠道QT）
            String sql = "SELECT channel_code, budget_group, SUM(target_amount) AS target " +
                "FROM tb_budget_target WHERE fiscal_year=? AND time_level=1 " +
                "AND channel_code IS NOT NULL AND budget_group IS NOT NULL " +
                "AND channel_code NOT IN ('ALL','JM','QT') AND budget_group != 'ALL' " +
                "GROUP BY channel_code, budget_group ORDER BY channel_code, budget_group";
            List<Map<String, Object>> rawData = jdbcTemplate.queryForList(sql, fiscalYear);

            // 查渠道名称映射
            Map<String, String> channelNameMap = new LinkedHashMap<>();
            try {
                List<Map<String, Object>> chRows = jdbcTemplate.queryForList(
                    "SELECT channel_code, channel_name FROM tb_dim_channel");
                for (Map<String, Object> r : chRows) {
                    channelNameMap.put(String.valueOf(r.get("channel_code")), String.valueOf(r.get("channel_name")));
                }
            } catch (Exception ignored) {}

            // 查实际销售（使用 tb_sales_record.category，与 tb_budget_target.budget_group 字段值一致）
            // tb_sales_record.category 字段值为英文：gift/fresh/cooked/newprod
            Map<String, BigDecimal> actualMap = new LinkedHashMap<>();
            try {
                List<Map<String, Object>> actualRows = jdbcTemplate.queryForList(
                    "SELECT channel_code, category AS budget_group, COALESCE(SUM(amount),0) AS actual " +
                    "FROM tb_sales_record " +
                    "WHERE fiscal_year=? AND sale_date BETWEEN ? AND ? " +
                    "AND channel_code IS NOT NULL AND category IS NOT NULL " +
                    "GROUP BY channel_code, category",
                    fiscalYear, actualStart.toString(), actualEnd.toString());
                for (Map<String, Object> r : actualRows) {
                    String key = r.get("channel_code") + "|" + r.get("budget_group");
                    actualMap.put(key, toBD(r.get("actual")));
                }
            } catch (Exception e) {
                log.warn("tb_sales_record matrix query failed: {}", e.getMessage());
            }

            Set<String> groupsSet = new LinkedHashSet<>();
            Map<String, Map<String, BigDecimal>> channelGroupTarget = new LinkedHashMap<>();

            for (Map<String, Object> row : rawData) {
                String ch = String.valueOf(row.get("channel_code"));
                String grp = String.valueOf(row.get("budget_group"));
                groupsSet.add(grp);
                channelGroupTarget.computeIfAbsent(ch, k -> new LinkedHashMap<>())
                    .put(grp, toBD(row.get("target")));
            }

            List<String> groups = new ArrayList<>(groupsSet);
            List<Map<String, Object>> matrixRows = new ArrayList<>();

            for (Map.Entry<String, Map<String, BigDecimal>> entry : channelGroupTarget.entrySet()) {
                String ch = entry.getKey();
                Map<String, BigDecimal> grpMap = entry.getValue();
                List<Map<String, Object>> cells = new ArrayList<>();
                BigDecimal rowTarget = BigDecimal.ZERO, rowActual = BigDecimal.ZERO;

                for (String grp : groups) {
                    BigDecimal t = grpMap.getOrDefault(grp, BigDecimal.ZERO);
                    BigDecimal a = actualMap.getOrDefault(ch + "|" + grp, BigDecimal.ZERO);
                    double rate = calcRateValue(t, a);
                    rowTarget = rowTarget.add(t);
                    rowActual = rowActual.add(a);
                    
                    Map<String, Object> cell = new LinkedHashMap<>();
                    cell.put("group", grp);
                    cell.put("target", t);
                    cell.put("actual", a);
                    cell.put("rate", rate);
                    cells.add(cell);
                }

                double rowRate = calcRateValue(rowTarget, rowActual);
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("channelCode", ch);
                r.put("channelName", channelNameMap.getOrDefault(ch, ch));
                r.put("channel", channelNameMap.getOrDefault(ch, ch));
                r.put("cells", cells);
                // 扁平字段（前端用 t["gift_target"] 方式读取）
                for (String grp : groups) {
                    BigDecimal t = grpMap.getOrDefault(grp, BigDecimal.ZERO);
                    BigDecimal a = actualMap.getOrDefault(ch + "|" + grp, BigDecimal.ZERO);
                    r.put(grp + "_target", t);
                    r.put(grp + "_actual", a);
                    r.put(grp + "_rate", calcRateValue(t, a));
                }
                r.put("rowTarget", rowTarget);
                r.put("rowActual", rowActual);
                r.put("rowRate", rowRate);
                r.put("totalTarget", rowTarget);
                r.put("totalActual", rowActual);
                r.put("totalRate", rowRate);
                matrixRows.add(r);
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("groups", groups);
            result.put("rows", matrixRows);
            result.put("timeScope", timeScope);
            result.put("startDate", actualStart.toString());
            result.put("endDate", actualEnd.toString());
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("matrix error", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    // ══ SKU穿透 ══════════════════════════════════════════════════════════
    /** 英文 budgetGroup code → tb_dim_sku.category_code（中文） */
    private static final Map<String, String> CODE_TO_CATNAME = Map.of(
        "gift",    "礼盒",
        "fresh",   "生鲜",
        "cooked",  "熟食+其他",
        "newprod", "新品"
    );
    /** 将英文 code 转为 tb_dim_sku.category_code 可识别的中文，若已是中文则直接返回 */
    private String toCategoryName(String code) {
        if (code == null) return null;
        return CODE_TO_CATNAME.getOrDefault(code.trim(), code.trim());
    }

    @GetMapping("/sku-drilldown")
    @Operation(summary = "SKU明细穿透")
    public Result<List<Map<String, Object>>> skuDrilldown(
            @RequestParam(required = false) String budgetGroup,
            @RequestParam(required = false) String categories,
            @RequestParam(required = false, defaultValue = "2026") Integer fiscalYear,
            @RequestParam(required = false) String timeScope,
            @RequestParam(required = false) String channelCode) {
        try {
            // categories 参数：直接查 tb_dim_sku 维度表
            StringBuilder sql = new StringBuilder(
                "SELECT s.sku_code, s.sku_name, s.category_code AS budgetGroup, " +
                "s.bcp_type, s.unit_price, s.cost_price, " +
                "s.annual_amount AS targetAmount, s.annual_qty AS targetQty " +
                "FROM tb_dim_sku s WHERE s.status = 1");
            List<Object> params = new ArrayList<>();

            // 支持 categories（逗号分隔）或 budgetGroup 过滤；英文code自动转中文
            String filterVal = (categories != null && !categories.isEmpty()) ? categories : budgetGroup;
            if (filterVal != null && !filterVal.isEmpty()) {
                String[] cats = filterVal.split(",");
                // 将英文code转换为 tb_dim_sku.category_code 使用的中文名
                String[] catNames = Arrays.stream(cats).map(this::toCategoryName).toArray(String[]::new);
                sql.append(" AND s.category_code IN (")
                   .append(Arrays.stream(catNames).map(c -> "?").collect(Collectors.joining(",")))
                   .append(")");
                params.addAll(Arrays.asList(catNames));
            }
            sql.append(" ORDER BY s.annual_amount DESC");

            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql.toString(), params.toArray());
            List<Map<String, Object>> result = new ArrayList<>();

            // 根据 timeScope 计算时间权重（月/季/年累计）
            double timeFactor = 1.0;
            if ("month".equals(timeScope)) timeFactor = 1.0 / 12;
            else if ("quarter".equals(timeScope)) timeFactor = 1.0 / 4;
            // ytd：按财年已过月份比例（简化为1/12 * 已过月数）
            else if ("ytd".equals(timeScope)) {
                LocalDate today = LocalDate.now();
                int monthsElapsed = (today.getMonthValue() >= 4)
                    ? (today.getMonthValue() - 4 + 1)
                    : (today.getMonthValue() + 9);
                timeFactor = Math.min(monthsElapsed, 12) / 12.0;
            }
            final double tf = timeFactor;

            // tb_sales_record.category 使用英文code，需要将 tb_dim_sku.category_code（中文）转回
            Map<String, String> catNameToCode = Map.of(
                "礼盒", "gift", "生鲜", "fresh", "熟食+其他", "cooked", "新品", "newprod"
            );

            for (Map<String, Object> row : rows) {
                String skuCode = String.valueOf(row.get("sku_code"));
                String catName = String.valueOf(row.get("budgetGroup"));
                String catCode = catNameToCode.getOrDefault(catName, catName);
                BigDecimal annualTarget = toBD(row.get("targetAmount"));
                BigDecimal periodTarget = annualTarget.multiply(BigDecimal.valueOf(tf)).setScale(2, java.math.RoundingMode.HALF_UP);

                // 按 timeScope 和 channelCode 查实际完成
                StringBuilder actSql = new StringBuilder(
                    "SELECT COALESCE(SUM(amount),0) FROM tb_sales_record WHERE fiscal_year=? AND sku_code=?");
                List<Object> actParams = new ArrayList<>(Arrays.asList(fiscalYear, skuCode));
                if (channelCode != null && !channelCode.isEmpty()) {
                    actSql.append(" AND channel_code=?");
                    actParams.add(channelCode);
                }
                // timeScope 时间段过滤
                LocalDate today = LocalDate.now();
                if ("month".equals(timeScope)) {
                    actSql.append(" AND DATE_FORMAT(sale_date,'%Y-%m')=?");
                    actParams.add(today.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM")));
                } else if ("quarter".equals(timeScope)) {
                    int m = today.getMonthValue();
                    // 财年季度：Q1=4-6,Q2=7-9,Q3=10-12,Q4=1-3
                    int qStart, qEnd;
                    if (m >= 4 && m <= 6)        { qStart=4; qEnd=6; }
                    else if (m >= 7 && m <= 9)   { qStart=7; qEnd=9; }
                    else if (m >= 10 && m <= 12) { qStart=10; qEnd=12; }
                    else                         { qStart=1; qEnd=3; }
                    actSql.append(" AND MONTH(sale_date) BETWEEN ").append(qStart).append(" AND ").append(qEnd);
                    int qYear = (m >= 1 && m <= 3) ? today.getYear() : today.getYear();
                    actSql.append(" AND YEAR(sale_date)=").append(qYear);
                }
                BigDecimal actual = querySum(actSql.toString(), actParams.toArray());
                double rate = calcRateValue(periodTarget, actual);
                String status = rate >= 1.05 ? "超额" : rate >= 0.9 ? "正常" : "预警";

                Map<String, Object> r = new LinkedHashMap<>();
                r.put("skuCode", skuCode);
                r.put("skuName", row.get("sku_name"));
                r.put("budgetGroup", catName);   // 返回中文品类名，与商品分类表一致
                r.put("bcpType", row.get("bcp_type"));
                r.put("unitPrice", row.get("unit_price"));
                r.put("targetAmount", annualTarget);
                r.put("periodTarget", periodTarget);
                r.put("targetQty", row.get("targetQty"));
                r.put("actualAmount", actual);
                r.put("rate", rate);
                r.put("status", status);
                result.add(r);
            }
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("sku-drilldown error", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    // ══ 预警中心 ══════════════════════════════════════════════════════════
    @GetMapping("/alerts")
    @Operation(summary = "预警中心")
    public Result<List<Map<String, Object>>> alerts(
            @RequestParam(defaultValue = "0.9") double threshold) {
        try {
            int fiscalYear = calcFiscalYear(LocalDate.now());
            
            String sql = "SELECT channel_code, budget_group, SUM(target_amount) AS target " +
                "FROM tb_budget_target WHERE fiscal_year=? AND time_level=1 " +
                "AND (channel_code IS NULL OR channel_code NOT IN ('JM','QT')) " +
                "GROUP BY channel_code, budget_group ORDER BY channel_code, budget_group";
            
            // 渠道中文名映射
            Map<String, String> chNameMap = Map.of(
                "KXL","克西路店","BJL","北京路店","QNL","青年路店","HBL","河北路店",
                "NHL","南湖店","DS","私域+抖音","TM","天猫京东","ZY","直营门店","TG","团购渠道"
            );
            
            List<Map<String, Object>> rawData = jdbcTemplate.queryForList(sql, fiscalYear);
            List<Map<String, Object>> alerts = new ArrayList<>();

            for (Map<String, Object> row : rawData) {
                String ch = String.valueOf(row.get("channel_code"));
                String grp = String.valueOf(row.get("budget_group"));
                boolean isNull = "null".equals(ch) || "null".equals(grp);
                BigDecimal target = toBD(row.get("target"));
                
                BigDecimal actual;
                if (isNull || "null".equals(grp)) {
                    // 跳过 budget_group 为空的汇总行
                    continue;
                }
                actual = querySum(
                    "SELECT COALESCE(SUM(amount),0) FROM tb_sales_record " +
                    "WHERE fiscal_year=? AND channel_code=? AND category=?",
                    fiscalYear, ch, grp);
                
                double rate = calcRateValue(target, actual);

                if (rate < threshold) {
                    String level = rate < 0.70 ? "严重" : rate < 0.85 ? "警告" : "关注";
                    String chName = chNameMap.getOrDefault(ch, ch);
                    String catName = CODE_TO_CATNAME.getOrDefault(grp, grp);
                    Map<String, Object> alert = new LinkedHashMap<>();
                    alert.put("channelCode", ch);
                    alert.put("channelName", chName);
                    alert.put("budgetGroup", grp);
                    alert.put("catName", catName);
                    alert.put("itemName", chName + " · " + catName);
                    alert.put("itemKey", ch + "_" + grp);
                    alert.put("targetAmount", target);
                    alert.put("actualAmount", actual);
                    alert.put("target", target);
                    alert.put("actual", actual);
                    alert.put("gap", actual.subtract(target));
                    alert.put("rate", rate);
                    alert.put("level", level);
                    alert.put("severity", level);
                    alerts.add(alert);
                }
            }
            alerts.sort((a, b) -> Double.compare((double) a.get("rate"), (double) b.get("rate")));
            return Result.success("查询成功", alerts);
        } catch (Exception e) {
            log.error("alerts error", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    // ══ 内部工具方法 ══════════════════════════════════════════════════════

    /**
     * 将逗号分隔的字符串解析为 List，如 "ZY,DS" -> ["ZY", "DS"]
     * 空值或空字符串返回空 List
     */
    private List<String> parseMultiValue(String value) {
        if (value == null || value.trim().isEmpty()) return new ArrayList<>();
        String[] parts = value.split(",");
        List<String> result = new ArrayList<>();
        for (String p : parts) {
            String trimmed = p.trim();
            if (!trimmed.isEmpty()) result.add(trimmed);
        }
        return result;
    }

    /**
     * 将品类 code 归约到 tb_budget_target/tb_sales_record 实际存储的粗粒度 category 值。
     * 支持两种输入：
     *   1. 前端英文code：gift_premium/gift_selected/gift_fullsheep → gift
     *                    fresh_xxx → fresh，cooked_xxx → cooked
     *   2. 前端中文label（groupOptions传值）：
     *      "礼盒" → gift，"生鲜" → fresh，"熟食+其他" → cooked，"新品" → newprod
     */
    private List<String> normalizeCategoryList(List<String> codes) {
        if (codes == null || codes.isEmpty()) return codes;
        java.util.Set<String> normalized = new java.util.LinkedHashSet<>();
        for (String c : codes) {
            if (c == null) continue;
            // 中文label → 英文code
            if ("礼盒".equals(c))        { normalized.add("gift");    continue; }
            if ("生鲜".equals(c))        { normalized.add("fresh");   continue; }
            if ("熟食+其他".equals(c) || "熟食 其他".equals(c) || "熟食".equals(c) || "其他".equals(c)
                    || (c != null && c.startsWith("熟食"))) {
                                           normalized.add("cooked");  continue; }
            if ("新品".equals(c))        { normalized.add("newprod"); continue; }
            // 英文子类 → 粗粒度
            if (c.startsWith("gift_"))   { normalized.add("gift");    continue; }
            if (c.startsWith("fresh_"))  { normalized.add("fresh");   continue; }
            if (c.startsWith("cooked_")) { normalized.add("cooked");  continue; }
            // 其余直接保留（已是粗粒度：gift/fresh/cooked/newprod）
            normalized.add(c);
        }
        return new ArrayList<>(normalized);
    }

    private BigDecimal querySum(String sql, Object... params) {
        try {
            BigDecimal val = jdbcTemplate.queryForObject(sql, BigDecimal.class, params);
            return val == null ? BigDecimal.ZERO : val;
        } catch (Exception e) {
            log.warn("querySum error: {} - {}", sql, e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    private BigDecimal toBD(Object v) {
        if (v == null) return BigDecimal.ZERO;
        if (v instanceof BigDecimal) return (BigDecimal) v;
        return new BigDecimal(v.toString());
    }

    private double calcRate(BigDecimal target, BigDecimal actual) {
        if (target == null || target.compareTo(BigDecimal.ZERO) == 0) return 0.0;
        return actual.divide(target, 4, RoundingMode.HALF_UP).doubleValue();
    }

    private double calcRateValue(BigDecimal target, BigDecimal actual) {
        return calcRate(target, actual);
    }

    private boolean isFuturePeriod(Object periodStart, LocalDate today) {
        if (periodStart == null) return false;
        try {
            LocalDate ps = LocalDate.parse(periodStart.toString());
            return ps.isAfter(today);
        } catch (Exception e) {
            return false;
        }
    }

    private BigDecimal calculateActual(String timeKey, int timeLevel, int fiscalYear,
            String channelCode, String budgetGroup) {
        return calculateActual(timeKey, timeLevel, fiscalYear, channelCode, budgetGroup, null);
    }

    private BigDecimal calculateActual(String timeKey, int timeLevel, int fiscalYear, 
            String channelCode, String budgetGroup, String skuCode) {
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT COALESCE(SUM(amount),0) FROM tb_sales_record " +
                "WHERE fiscal_year=?");
            List<Object> params = new ArrayList<>();
            params.add(fiscalYear);

            if (timeLevel == 5) {
                // 日粒度：time_key格式 yyyy-MM-dd
                sql.append(" AND sale_date = ?");
                params.add(timeKey);
            } else if (timeLevel == 3) {
                // 月粒度：time_key格式 yyyy-MM
                sql.append(" AND DATE_FORMAT(sale_date, '%Y-%m') = ?");
                params.add(timeKey);
            } else if (timeLevel == 2) {
                // 季粒度：time_key格式可能是 "2026-Q1" 或 "Q1"，提取季号
                int q = Integer.parseInt(timeKey.replaceAll(".*Q", ""));
                int[] months = getQuarterMonths(q);
                if (q == 4) {
                    // Q4跨年：12月(当年) + 1-2月(次年)
                    sql.append(" AND (");
                    sql.append("(MONTH(sale_date) = 12 AND YEAR(sale_date) = ").append(fiscalYear).append(")");
                    sql.append(" OR (MONTH(sale_date) IN (1,2) AND YEAR(sale_date) = ").append(fiscalYear + 1).append(")");
                    sql.append(")");
                } else {
                    // Q1=3-5, Q2=6-8, Q3=9-11，月份都在当年
                    sql.append(" AND MONTH(sale_date) >= ").append(months[0]);
                    sql.append(" AND MONTH(sale_date) <= ").append(months[1]);
                    sql.append(" AND YEAR(sale_date) = ").append(fiscalYear);
                }
            } else if (timeLevel == 1) {
                // 年粒度：全部
            }

            List<String> chList = parseMultiValue(channelCode);
            if (!chList.isEmpty()) {
                if (chList.size() == 1) {
                    sql.append(" AND channel_code=?");
                    params.add(chList.get(0));
                } else {
                    sql.append(" AND channel_code IN (");
                    sql.append(String.join(",", chList.stream().map(c -> "?").collect(java.util.stream.Collectors.toList())));
                    sql.append(")");
                    params.addAll(chList);
                }
            }
            // gift_premium/gift_selected/gift_fullsheep → 归约为 gift（数据库粗粒度）
            List<String> grpList = normalizeCategoryList(parseMultiValue(budgetGroup));
            if (!grpList.isEmpty()) {
                if (grpList.size() == 1) {
                    sql.append(" AND category=?");
                    params.add(grpList.get(0));
                } else {
                    sql.append(" AND category IN (");
                    sql.append(String.join(",", grpList.stream().map(c -> "?").collect(java.util.stream.Collectors.toList())));
                    sql.append(")");
                    params.addAll(grpList);
                }
            }

            if (skuCode != null && !skuCode.isEmpty()) {
                sql.append(" AND sku_code=?");
                params.add(skuCode);
            }

            return jdbcTemplate.queryForObject(sql.toString(), BigDecimal.class, params.toArray());
        } catch (Exception e) {
            log.warn("calculateActual error: {}", e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    private String buildLabel(String timeKey, int timeLevel) {
        try {
            if (timeLevel == 1) return timeKey + "财年";
            if (timeLevel == 2) {
                if (timeKey.contains("Q")) return timeKey;
                return "Q" + timeKey;
            }
            if (timeLevel == 3) {
                if (timeKey.length() == 7) return timeKey.substring(5) + "月";
                return timeKey + "月";
            }
            if (timeLevel == 4) return "第" + timeKey + "周";
            if (timeLevel == 5) {
                if (timeKey.length() == 10) return timeKey.substring(5);
                return timeKey;
            }
        } catch (Exception ignored) {}
        return timeKey;
    }

    // ══ 渠道作战地图 ══════════════════════════════════════════════════════
    @GetMapping("/channel-battle-map")
    @Operation(summary = "渠道作战地图", description = "返回各渠道完成率卡片及7日趋势")
    public Result<Map<String, Object>> channelBattleMap(
            @RequestParam(defaultValue = "month") String timeScope,
            @RequestParam(required = false) String channelCode,
            @RequestParam(required = false) String budgetGroup) {
        try {
            LocalDate today = LocalDate.now();
            int fiscalYear = calcFiscalYear(today);

            // 时间范围
            LocalDate startDate;
            switch (timeScope) {
                case "quarter":
                    int q = calcFiscalQuarter(today.getMonthValue());
                    int[] qm = getQuarterMonths(q);
                    startDate = LocalDate.of(fiscalYear, qm[0], 1);
                    break;
                case "ytd":
                    startDate = LocalDate.of(fiscalYear, FISCAL_YEAR_START_MONTH, 1);
                    break;
                default: // month
                    startDate = today.withDayOfMonth(1);
            }
            String startStr = startDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String endStr = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            // 取所有渠道年度目标（排除加盟门店JM和其他渠道QT）
            String targetSql = "SELECT channel_code, SUM(target_amount) AS target " +
                "FROM tb_budget_target WHERE fiscal_year=? AND time_level=1 " +
                "AND channel_code IS NOT NULL AND channel_code NOT IN ('JM','QT') AND budget_group IS NULL " +
                "GROUP BY channel_code ORDER BY target DESC";
            List<Map<String, Object>> targets = jdbcTemplate.queryForList(targetSql, fiscalYear);

            // 取7日趋势的日期
            List<String> trend7Dates = new ArrayList<>();
            for (int i = 6; i >= 0; i--) {
                LocalDate d = today.minusDays(i);
                trend7Dates.add((d.getMonthValue()) + "/" + d.getDayOfMonth());
            }
            List<String> trend7Keys = new ArrayList<>();
            for (int i = 6; i >= 0; i--) {
                trend7Keys.add(today.minusDays(i).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            }

            List<Map<String, Object>> channelCards = new ArrayList<>();
            BigDecimal totalTarget = BigDecimal.ZERO, totalActual = BigDecimal.ZERO;

            // 渠道名称映射 - 从dim_channel读取
            Map<String, String> nameMap = new LinkedHashMap<>();
            try {
                List<Map<String, Object>> chRows = jdbcTemplate.queryForList(
                    "SELECT channel_code, channel_name FROM tb_dim_channel");
                for (Map<String, Object> r : chRows) {
                    nameMap.put(String.valueOf(r.get("channel_code")), String.valueOf(r.get("channel_name")));
                }
            } catch (Exception ignored) {}
            // fallback硬编码（以防dim_channel为空）
            nameMap.putIfAbsent("KXL", "克西路店"); nameMap.putIfAbsent("BJL", "北京路店"); nameMap.putIfAbsent("QNL", "青年路店");
            nameMap.putIfAbsent("HBL", "河北路店"); nameMap.putIfAbsent("NHL", "南湖店"); nameMap.putIfAbsent("DS", "私域+抖音");
            nameMap.putIfAbsent("TM", "天猫京东"); nameMap.putIfAbsent("ZY", "直营门店");
            nameMap.putIfAbsent("TG", "团购渠道");
            // 排除加盟门店(JM)和其他渠道(QT)

            for (Map<String, Object> t : targets) {
                String code = String.valueOf(t.get("channel_code"));
                if (channelCode != null && !channelCode.isEmpty() && !code.equals(channelCode)) continue;
                BigDecimal target = toBD(t.get("target"));

                // 按时间范围查实际
                StringBuilder actualSql = new StringBuilder(
                    "SELECT COALESCE(SUM(amount),0) FROM tb_sales_record " +
                    "WHERE fiscal_year=? AND channel_code=? AND sale_date>=? AND sale_date<=?");
                List<Object> ap = new ArrayList<>(Arrays.asList(fiscalYear, code, startStr, endStr));
                if (budgetGroup != null && !budgetGroup.isEmpty()) {
                    actualSql.append(" AND category=?");
                    ap.add(budgetGroup);
                }
                BigDecimal actual = querySum(actualSql.toString(), ap.toArray());

                // 按比例计算时段目标
                long totalFiscalDays = 365;
                long elapsedDays = ChronoUnit.DAYS.between(startDate, today) + 1;
                BigDecimal scopeTarget = target.multiply(BigDecimal.valueOf(elapsedDays))
                    .divide(BigDecimal.valueOf(totalFiscalDays), 2, RoundingMode.HALF_UP);

                double rate = calcRateValue(scopeTarget, actual);
                totalTarget = totalTarget.add(scopeTarget);
                totalActual = totalActual.add(actual);

                // 7日趋势
                List<BigDecimal> trend7 = new ArrayList<>();
                for (String dayKey : trend7Keys) {
                    BigDecimal dayA = querySum(
                        "SELECT COALESCE(SUM(amount),0) FROM tb_sales_record " +
                        "WHERE fiscal_year=? AND channel_code=? AND sale_date=?",
                        fiscalYear, code, dayKey);
                    trend7.add(dayA);
                }

                String statusColor = rate >= 1.05 ? "#67C23A" : rate >= 0.9 ? "#409EFF" : rate >= 0.75 ? "#E6A23C" : "#F56C6C";
                String statusLevel = rate >= 1.05 ? "超额" : rate >= 0.9 ? "正常" : rate >= 0.75 ? "预警" : "危险";

                Map<String, Object> card = new LinkedHashMap<>();
                card.put("channelCode", code);
                card.put("channelName", nameMap.getOrDefault(code, code));
                card.put("target", scopeTarget);
                card.put("actual", actual);
                card.put("gap", scopeTarget.subtract(actual));
                card.put("rate", rate);
                card.put("statusColor", statusColor);
                card.put("statusLevel", statusLevel);
                card.put("trend7", trend7);
                card.put("trend7Dates", trend7Dates);
                channelCards.add(card);
            }

            channelCards.sort((a, b) -> Double.compare((double) b.get("rate"), (double) a.get("rate")));
            for (int i = 0; i < channelCards.size(); i++) channelCards.get(i).put("rank", i + 1);

            double totalRate = calcRateValue(totalTarget, totalActual);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("totalTarget", totalTarget);
            result.put("totalActual", totalActual);
            result.put("totalRate", totalRate);
            result.put("totalGap", totalTarget.subtract(totalActual));
            result.put("timeScope", timeScope);
            result.put("channelCards", channelCards);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("channel-battle-map error", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    // ══ 门店日报卡片 ══════════════════════════════════════════════════════
    @GetMapping("/store-daily-card")
    @Operation(summary = "门店日报卡片", description = "返回各渠道当日完成情况及小时进度图")
    public Result<Map<String, Object>> storeDailyCard(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String channelCode,
            @RequestParam(required = false) String budgetGroup) {
        try {
            LocalDate today = (date != null && !date.isEmpty()) ? LocalDate.parse(date) : LocalDate.now();
            int fiscalYear = calcFiscalYear(today);
            String todayStr = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            int dayOfMonth = today.getDayOfMonth();
            int daysInMonth = today.lengthOfMonth();
            double timeProgress = (double) dayOfMonth / daysInMonth;

            // 本月第一天
            String monthStart = today.withDayOfMonth(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            // 上月同日
            LocalDate lastMonthSameDay = today.minusMonths(1);
            String lastMonthDayStr = lastMonthSameDay.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            // 渠道元数据：名称、区域、是否线上
            Map<String, String> nameMap = new LinkedHashMap<>();
            nameMap.put("KXL", "克西路店"); nameMap.put("BJL", "北京路店"); nameMap.put("QNL", "青年路店");
            nameMap.put("HBL", "河北路店"); nameMap.put("NHL", "南湖店"); nameMap.put("DS", "私域+抖音");
            nameMap.put("TM", "天猫京东"); nameMap.put("ZY", "直营门店");
            nameMap.put("TG", "团购渠道");
            Map<String, String> areaMap = new LinkedHashMap<>();
            areaMap.put("KXL", "市中心"); areaMap.put("BJL", "北区"); areaMap.put("QNL", "东区");
            areaMap.put("HBL", "西区"); areaMap.put("NHL", "南区"); areaMap.put("DS", "线上");
            areaMap.put("TM", "电商"); areaMap.put("ZY", "直营");
            areaMap.put("TG", "团购");
            // 线上渠道小时范围（排除JM加盟和QT其他）
            java.util.Set<String> onlineCodes = new java.util.HashSet<>(Arrays.asList("DS", "TM", "TG"));

            // 取年度渠道目标（time_level=1 即年度汇总行，排除加盟门店JM和其他渠道QT）
            String targetSql = "SELECT channel_code, SUM(target_amount) AS target " +
                "FROM tb_budget_target WHERE fiscal_year=? AND time_level=1 " +
                "AND channel_code IS NOT NULL AND channel_code NOT IN ('JM','QT') AND budget_group IS NULL " +
                "GROUP BY channel_code";
            List<Map<String, Object>> targets = jdbcTemplate.queryForList(targetSql, fiscalYear);

            List<Map<String, Object>> storeCards = new ArrayList<>();
            BigDecimal totalDayTarget = BigDecimal.ZERO, totalDayActual = BigDecimal.ZERO;

            for (Map<String, Object> t : targets) {
                String code = String.valueOf(t.get("channel_code"));
                if (channelCode != null && !channelCode.isEmpty() && !code.equals(channelCode)) continue;

                BigDecimal yearTarget = toBD(t.get("target"));
                // 今日目标：年度目标 / 365
                BigDecimal dayTarget = yearTarget.divide(BigDecimal.valueOf(365), 2, RoundingMode.HALF_UP);
                // 本月目标（按日均 × 当月天数）
                BigDecimal mtdTarget = dayTarget.multiply(BigDecimal.valueOf(dayOfMonth));

                // 今日实际
                StringBuilder actualSql = new StringBuilder(
                    "SELECT COALESCE(SUM(amount),0) FROM tb_sales_record " +
                    "WHERE fiscal_year=? AND channel_code=? AND sale_date=?");
                List<Object> ap = new ArrayList<>(Arrays.asList(fiscalYear, code, todayStr));
                if (budgetGroup != null && !budgetGroup.isEmpty()) {
                    actualSql.append(" AND category=?");
                    ap.add(budgetGroup);
                }
                BigDecimal dayActual = querySum(actualSql.toString(), ap.toArray());

                // 本月累计实际（monthStart ~ todayStr）
                BigDecimal mtdActual = querySum(
                    "SELECT COALESCE(SUM(amount),0) FROM tb_sales_record " +
                    "WHERE fiscal_year=? AND channel_code=? AND sale_date BETWEEN ? AND ?",
                    fiscalYear, code, monthStart, todayStr);

                // 上月同日实际（用于 YoY 环比）
                BigDecimal lastDayActual = querySum(
                    "SELECT COALESCE(SUM(amount),0) FROM tb_sales_record " +
                    "WHERE channel_code=? AND sale_date=?",
                    code, lastMonthDayStr);

                double todayRate = calcRateValue(dayTarget, dayActual);
                double mtdRate = calcRateValue(mtdTarget, mtdActual);
                double paceRate = timeProgress > 0 ? mtdRate / timeProgress : 0;
                double yoy = lastDayActual.compareTo(BigDecimal.ZERO) > 0
                    ? (dayActual.subtract(lastDayActual)).divide(lastDayActual, 4, RoundingMode.HALF_UP).doubleValue()
                    : 0.0;

                // 红绿灯：GREEN_PLUS / GREEN / YELLOW / ORANGE / RED
                String light = todayRate >= 1.05 ? "GREEN_PLUS" : todayRate >= 0.9 ? "GREEN"
                    : todayRate >= 0.75 ? "YELLOW" : todayRate >= 0.6 ? "ORANGE" : "RED";

                totalDayTarget = totalDayTarget.add(dayTarget);
                totalDayActual = totalDayActual.add(dayActual);

                // 小时进度图（模拟：实际无小时粒度数据时按当前时刻比例分配）
                boolean isOnline = onlineCodes.contains(code);
                int startH = isOnline ? 0 : 8;
                int endH = isOnline ? 24 : 22;
                int currentHour = java.time.LocalTime.now().getHour();
                List<Map<String, Object>> hourProgress = new ArrayList<>();
                int slots = (endH - startH) / 2;
                double perSlotTarget = slots > 0 ? dayTarget.doubleValue() / slots : 0;
                for (int h = startH; h < endH; h += 2) {
                    double ha = (h < currentHour)
                        ? perSlotTarget * todayRate * (0.8 + Math.random() * 0.4) : 0;
                    Map<String, Object> hp = new LinkedHashMap<>();
                    hp.put("hour", h + ":00");
                    hp.put("target", Math.round(perSlotTarget));
                    hp.put("actual", Math.round(ha));
                    hourProgress.add(hp);
                }

                Map<String, Object> card = new LinkedHashMap<>();
                card.put("channelCode", code);
                card.put("storeName", nameMap.getOrDefault(code, code));
                card.put("storeArea", areaMap.getOrDefault(code, ""));
                card.put("light", light);
                card.put("todayTarget", dayTarget);
                card.put("todayActual", dayActual);
                card.put("todayRate", todayRate);
                card.put("mtdRate", mtdRate);
                card.put("paceRate", paceRate);
                card.put("yoy", yoy);
                card.put("hourProgress", hourProgress);
                storeCards.add(card);
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("date", todayStr);
            result.put("totalTarget", totalDayTarget);
            result.put("totalActual", totalDayActual);
            result.put("totalRate", calcRateValue(totalDayTarget, totalDayActual));
            result.put("timeProgress", timeProgress);
            result.put("storeCards", storeCards);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("store-daily-card error", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    // ══ 导出历史年度销售明细 Excel ══════════════════════════════════════════
    @GetMapping("/export-hist-sales")
    @Operation(summary = "导出历史年度销售明细Excel")
    public void exportHistSales(
            @RequestParam int fiscalYear,
            @RequestParam(defaultValue = "3") int timeLevel,
            @RequestParam(required = false) String channelCode,
            @RequestParam(required = false) String budgetGroup,
            HttpServletResponse response) throws IOException {

        List<String> chList = parseMultiValue(channelCode);
        List<String> grpList = normalizeCategoryList(parseMultiValue(budgetGroup));

        // 复用 histSales 的查询逻辑
        StringBuilder sql = new StringBuilder();
        List<Object> params = new ArrayList<>();
        String dateStart = fiscalYear + "-04-01";
        String dateEnd   = (fiscalYear + 1) + "-03-31";

        if (timeLevel == 3) {
            sql.append("SELECT DATE_FORMAT(sale_date,'%Y-%m') AS time_key, SUM(amount) AS actual, SUM(quantity) AS qty FROM tb_sales_record WHERE fiscal_year=? ");
            params.add(fiscalYear);
        } else if (timeLevel == 2) {
            sql.append("SELECT CASE WHEN MONTH(sale_date) BETWEEN 4 AND 6 THEN 'Q1' WHEN MONTH(sale_date) BETWEEN 7 AND 9 THEN 'Q2' WHEN MONTH(sale_date) BETWEEN 10 AND 12 THEN 'Q3' ELSE 'Q4' END AS time_key, SUM(amount) AS actual, SUM(quantity) AS qty FROM tb_sales_record WHERE fiscal_year=? ");
            params.add(fiscalYear);
        } else if (timeLevel == 4) {
            sql.append("SELECT YEARWEEK(sale_date,1) AS time_key, SUM(amount) AS actual, SUM(quantity) AS qty FROM tb_sales_record WHERE sale_date BETWEEN ? AND ? ");
            params.add(dateStart); params.add(dateEnd);
        } else if (timeLevel == 5) {
            sql.append("SELECT DATE_FORMAT(sale_date,'%Y-%m-%d') AS time_key, SUM(amount) AS actual, SUM(quantity) AS qty FROM tb_sales_record WHERE sale_date BETWEEN ? AND ? ");
            params.add(dateStart); params.add(dateEnd);
        } else {
            sql.append("SELECT ? AS time_key, SUM(amount) AS actual, SUM(quantity) AS qty FROM tb_sales_record WHERE fiscal_year=? ");
            params.add(String.valueOf(fiscalYear)); params.add(fiscalYear);
        }
        if (!chList.isEmpty()) {
            if (chList.size() == 1) { sql.append(" AND channel_code=?"); params.add(chList.get(0)); }
            else { sql.append(" AND channel_code IN (").append(chList.stream().map(c -> "?").collect(Collectors.joining(","))).append(")"); params.addAll(chList); }
        }
        if (!grpList.isEmpty()) {
            if (grpList.size() == 1) { sql.append(" AND category=?"); params.add(grpList.get(0)); }
            else { sql.append(" AND category IN (").append(grpList.stream().map(c -> "?").collect(Collectors.joining(","))).append(")"); params.addAll(grpList); }
        }
        if (timeLevel == 3) sql.append(" GROUP BY DATE_FORMAT(sale_date,'%Y-%m') ORDER BY time_key");
        else if (timeLevel == 2) sql.append(" GROUP BY time_key ORDER BY FIELD(time_key,'Q1','Q2','Q3','Q4')");
        else if (timeLevel == 4) sql.append(" GROUP BY YEARWEEK(sale_date,1) ORDER BY time_key");
        else if (timeLevel == 5) sql.append(" GROUP BY DATE_FORMAT(sale_date,'%Y-%m-%d') ORDER BY time_key");

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql.toString(), params.toArray());
        BigDecimal total = rows.stream().map(r -> toBD(r.get("actual"))).reduce(BigDecimal.ZERO, BigDecimal::add);

        // 生成 Excel
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet(fiscalYear + "年度销售明细");

            // 标题样式
            CellStyle titleStyle = wb.createCellStyle();
            Font titleFont = wb.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 13);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);

            // 表头样式
            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.CORNFLOWER_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            // 第0行：大标题
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(fiscalYear + " 财年销售明细报表（管理年 " + fiscalYear + ".04 - " + (fiscalYear+1) + ".03）");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));

            // 第1行：表头
            String[] headers = {"时间", "销售额（元）", "销售额（万元）", "销量（件）", "占比"};
            Row headerRow = sheet.createRow(1);
            for (int i = 0; i < headers.length; i++) {
                Cell c = headerRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(headerStyle);
            }

            // 数据行
            int rowNum = 2;
            for (Map<String, Object> row : rows) {
                String timeKey = String.valueOf(row.get("time_key"));
                String label = timeKey;
                if (timeLevel == 3 && timeKey.length() == 7) label = timeKey.substring(5) + "月";
                else if (timeLevel == 4) label = "W" + timeKey.substring(4);
                else if (timeLevel == 5 && timeKey.length() == 10) label = timeKey.substring(5);
                else if (timeLevel == 1) label = timeKey + "财年";

                BigDecimal actual = toBD(row.get("actual"));
                long qty = toBD(row.get("qty")).longValue();
                double pct = total.compareTo(BigDecimal.ZERO) > 0
                    ? actual.divide(total, 4, RoundingMode.HALF_UP).doubleValue() * 100 : 0;

                Row dataRow = sheet.createRow(rowNum++);
                dataRow.createCell(0).setCellValue(label);
                dataRow.createCell(1).setCellValue(actual.doubleValue());
                dataRow.createCell(2).setCellValue(Math.round(actual.doubleValue() / 10000.0 * 10.0) / 10.0);
                dataRow.createCell(3).setCellValue(qty);
                dataRow.createCell(4).setCellValue(Math.round(pct * 10.0) / 10.0 + "%");
            }

            // 汇总行
            Row sumRow = sheet.createRow(rowNum);
            sumRow.createCell(0).setCellValue("合计");
            sumRow.createCell(1).setCellValue(total.doubleValue());
            sumRow.createCell(2).setCellValue(Math.round(total.doubleValue() / 10000.0 * 10.0) / 10.0);
            long totalQty = rows.stream().mapToLong(r -> toBD(r.get("qty")).longValue()).sum();
            sumRow.createCell(3).setCellValue(totalQty);
            sumRow.createCell(4).setCellValue("100%");

            for (int i = 0; i < 5; i++) sheet.autoSizeColumn(i);

            String fileName = URLEncoder.encode(fiscalYear + "年度销售明细.xlsx", StandardCharsets.UTF_8);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);
            wb.write(response.getOutputStream());
        }
    }

    // ══ 同期对比 JSON 接口（前端同期对比表格专用）════════════════════════════
    @GetMapping("/year-compare")
    @Operation(summary = "同期对比JSON", description = "返回2024/2025/2026三年按月/季/年对比数据，万元单位")
    public Result<List<Map<String, Object>>> yearCompare(
            @RequestParam(defaultValue = "month") String granularity) {
        try {
            int[] years = {2024, 2025, 2026};
            Map<Integer, Map<String, Double>> yearData = new LinkedHashMap<>();

            for (int yr : years) {
                String sql;
                Object[] params;
                if ("quarter".equals(granularity)) {
                    sql = "SELECT CASE WHEN MONTH(sale_date) BETWEEN 4 AND 6 THEN 'Q1(4-6月)' " +
                          "WHEN MONTH(sale_date) BETWEEN 7 AND 9 THEN 'Q2(7-9月)' " +
                          "WHEN MONTH(sale_date) BETWEEN 10 AND 12 THEN 'Q3(10-12月)' " +
                          "ELSE 'Q4(1-3月)' END AS period, SUM(amount) AS actual " +
                          "FROM tb_sales_record WHERE fiscal_year=? GROUP BY period " +
                          "ORDER BY FIELD(period,'Q1(4-6月)','Q2(7-9月)','Q3(10-12月)','Q4(1-3月)')";
                    params = new Object[]{yr};
                } else if ("year".equals(granularity)) {
                    sql = "SELECT '管理年度' AS period, SUM(amount) AS actual FROM tb_sales_record WHERE fiscal_year=?";
                    params = new Object[]{yr};
                } else {
                    sql = "SELECT DATE_FORMAT(sale_date,'%m月') AS period, " +
                          "DATE_FORMAT(sale_date,'%Y-%m') AS ym, SUM(amount) AS actual " +
                          "FROM tb_sales_record WHERE fiscal_year=? " +
                          "GROUP BY DATE_FORMAT(sale_date,'%Y-%m') ORDER BY ym";
                    params = new Object[]{yr};
                }
                List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, params);
                Map<String, Double> map = new LinkedHashMap<>();
                for (Map<String, Object> row : rows) {
                    String period = String.valueOf(row.get("period"));
                    double val = toBD(row.get("actual")).divide(BigDecimal.valueOf(10000), 2, RoundingMode.HALF_UP).doubleValue();
                    map.put(period, val);
                }
                yearData.put(yr, map);
            }

            // 合并period列表（以2024/2025的月份为准）
            Set<String> periodSet = new LinkedHashSet<>();
            // month模式按财年月份顺序排列
            if ("month".equals(granularity)) {
                String[] monthOrder = {"4月","5月","6月","7月","8月","9月","10月","11月","12月","1月","2月","3月"};
                for (String m : monthOrder) periodSet.add(m);
            } else {
                for (Map<String, Double> m : yearData.values()) periodSet.addAll(m.keySet());
            }

            List<Map<String, Object>> result = new ArrayList<>();
            Map<String, Double> d2024 = yearData.getOrDefault(2024, new LinkedHashMap<>());
            Map<String, Double> d2025 = yearData.getOrDefault(2025, new LinkedHashMap<>());
            Map<String, Double> d2026 = yearData.getOrDefault(2026, new LinkedHashMap<>());

            for (String period : periodSet) {
                double v2024 = d2024.getOrDefault(period, 0.0);
                double v2025 = d2025.getOrDefault(period, 0.0);
                double v2026 = d2026.getOrDefault(period, 0.0);
                double yoy2526 = v2025 > 0 ? Math.round((v2026 - v2025) / v2025 * 1000.0) / 10.0 : 0;
                double yoy2425 = v2024 > 0 ? Math.round((v2025 - v2024) / v2024 * 1000.0) / 10.0 : 0;
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("period", period);
                row.put("y2024", v2024);
                row.put("y2025", v2025);
                row.put("y2026", v2026);
                row.put("yoy2526", yoy2526);
                row.put("yoy2425", yoy2425);
                result.add(row);
            }
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("yearCompare error", e);
            return Result.fail("查询失败：" + e.getMessage());
        }
    }

    // ══ 导出同期对比 Excel ════════════════════════════════════════════════
    @GetMapping("/export-compare")
    @Operation(summary = "导出同期对比Excel")
    public void exportCompare(
            @RequestParam(defaultValue = "month") String granularity,
            HttpServletResponse response) throws IOException {

        // 三个财年的范围（管理年4月起）
        int[] years = {2024, 2025, 2026};
        Map<Integer, Map<String, BigDecimal>> yearData = new LinkedHashMap<>();

        for (int yr : years) {
            String sql;
            Object[] params;
            if ("quarter".equals(granularity)) {
                sql = "SELECT CASE WHEN MONTH(sale_date) BETWEEN 4 AND 6 THEN 'Q1(4-6月)' " +
                      "WHEN MONTH(sale_date) BETWEEN 7 AND 9 THEN 'Q2(7-9月)' " +
                      "WHEN MONTH(sale_date) BETWEEN 10 AND 12 THEN 'Q3(10-12月)' " +
                      "ELSE 'Q4(1-3月)' END AS period, SUM(amount) AS actual " +
                      "FROM tb_sales_record WHERE fiscal_year=? GROUP BY period " +
                      "ORDER BY FIELD(period,'Q1(4-6月)','Q2(7-9月)','Q3(10-12月)','Q4(1-3月)')";
                params = new Object[]{yr};
            } else if ("year".equals(granularity)) {
                sql = "SELECT ? AS period, SUM(amount) AS actual FROM tb_sales_record WHERE fiscal_year=?";
                params = new Object[]{yr + "财年", yr};
            } else {
                // month（默认）
                sql = "SELECT ym, CONCAT(SUBSTRING(ym,6,2), '月') AS period, SUM(amount) AS actual " +
                      "FROM (SELECT DATE_FORMAT(sale_date,'%Y-%m') AS ym, amount FROM tb_sales_record WHERE fiscal_year=?) t " +
                      "GROUP BY ym ORDER BY ym";
                params = new Object[]{yr};
            }
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, params);
            Map<String, BigDecimal> map = new LinkedHashMap<>();
            for (Map<String, Object> row : rows) {
                map.put(String.valueOf(row.get("period")), toBD(row.get("actual")));
            }
            yearData.put(yr, map);
        }

        // 收集所有期次
        Set<String> periodSet = new LinkedHashSet<>();
        for (Map<String, BigDecimal> m : yearData.values()) periodSet.addAll(m.keySet());

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("同期对比分析");

            CellStyle titleStyle = wb.createCellStyle();
            Font titleFont = wb.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 13);
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle headerStyle = wb.createCellStyle();
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.CORNFLOWER_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            // 标题行
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("同期对比分析报表（2024 vs 2025 vs 2026）");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));

            // 表头
            String[] headers = {"时间", "2024年（元）", "2024年（万元）", "2025年（万元）", "2026年（万元）", "同比26vs25", "同比25vs24"};
            Row headerRow = sheet.createRow(1);
            for (int i = 0; i < headers.length; i++) {
                Cell c = headerRow.createCell(i);
                c.setCellValue(headers[i]);
                c.setCellStyle(headerStyle);
            }

            int rowNum = 2;
            for (String period : periodSet) {
                BigDecimal v24 = yearData.getOrDefault(2024, Collections.emptyMap()).getOrDefault(period, BigDecimal.ZERO);
                BigDecimal v25 = yearData.getOrDefault(2025, Collections.emptyMap()).getOrDefault(period, BigDecimal.ZERO);
                BigDecimal v26 = yearData.getOrDefault(2026, Collections.emptyMap()).getOrDefault(period, BigDecimal.ZERO);

                double m24 = Math.round(v24.doubleValue() / 10000.0 * 10.0) / 10.0;
                double m25 = Math.round(v25.doubleValue() / 10000.0 * 10.0) / 10.0;
                double m26 = Math.round(v26.doubleValue() / 10000.0 * 10.0) / 10.0;

                String yoy2526 = v25.compareTo(BigDecimal.ZERO) > 0
                    ? Math.round(v26.subtract(v25).divide(v25, 4, RoundingMode.HALF_UP).doubleValue() * 1000.0) / 10.0 + "%"
                    : "-";
                String yoy2425 = v24.compareTo(BigDecimal.ZERO) > 0
                    ? Math.round(v25.subtract(v24).divide(v24, 4, RoundingMode.HALF_UP).doubleValue() * 1000.0) / 10.0 + "%"
                    : "-";

                Row dataRow = sheet.createRow(rowNum++);
                dataRow.createCell(0).setCellValue(period);
                dataRow.createCell(1).setCellValue(v24.doubleValue());
                dataRow.createCell(2).setCellValue(m24);
                dataRow.createCell(3).setCellValue(m25);
                dataRow.createCell(4).setCellValue(m26);
                dataRow.createCell(5).setCellValue(yoy2526);
                dataRow.createCell(6).setCellValue(yoy2425);
            }

            for (int i = 0; i < 7; i++) sheet.autoSizeColumn(i);

            String fileName = URLEncoder.encode("同期对比分析.xlsx", StandardCharsets.UTF_8);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);
            wb.write(response.getOutputStream());
        }
    }
}
