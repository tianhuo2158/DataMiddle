package com.platform.module.finance.service.impl;

import com.platform.module.finance.mapper.BudgetTargetMapper;
import com.platform.module.finance.mapper.SalesActualMapper;
import com.platform.module.finance.service.BudgetDrilldownService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 销售穿透追踪 ServiceImpl
 */
@Slf4j
@Service
public class BudgetDrilldownServiceImpl implements BudgetDrilldownService {

    @Autowired
    private BudgetTargetMapper budgetTargetMapper;

    @Autowired
    private SalesActualMapper salesActualMapper;

    // 财务年起止日期
    private static final LocalDate FY2026_START = LocalDate.of(2026, 3, 1);
    private static final LocalDate FY2026_END   = LocalDate.of(2027, 2, 28);

    // 季度对应的日期范围（财务年）
    private static final Map<String, LocalDate[]> QUARTER_RANGE = new LinkedHashMap<>();
    static {
        QUARTER_RANGE.put("2026Q1", new LocalDate[]{LocalDate.of(2026,3,1),  LocalDate.of(2026,5,31)});
        QUARTER_RANGE.put("2026Q2", new LocalDate[]{LocalDate.of(2026,6,1),  LocalDate.of(2026,8,31)});
        QUARTER_RANGE.put("2026Q3", new LocalDate[]{LocalDate.of(2026,9,1),  LocalDate.of(2026,11,30)});
        QUARTER_RANGE.put("2026Q4", new LocalDate[]{LocalDate.of(2026,12,1), LocalDate.of(2027,2,28)});
    }

    @Override
    public Map<String, Object> getYearOverview(int fiscalYear) {
        LocalDate start = FY2026_START;
        LocalDate end   = FY2026_END;
        LocalDate today = LocalDate.now();
        // 实际数据截止今天
        LocalDate actualEnd = today.isBefore(end) ? today : end;

        // 年度预算目标（品类）
        List<Map<String, Object>> targets = budgetTargetMapper.sumTargets(
                fiscalYear, 1, start, end, "ALL", null);

        // 年累计实际（从财务年开始到今天）
        List<Map<String, Object>> actuals = salesActualMapper.sumByPeriod(
                start, actualEnd, null, null);

        Map<String, BigDecimal> targetMap = toGroupMap(targets, "budgetGroup", "targetAmount");
        Map<String, BigDecimal> actualMap = toGroupMap(actuals, "budgetGroup", "actualAmount");

        // 最新数据日期
        LocalDate latestDate = salesActualMapper.getLatestDate(fiscalYear);

        // 计算年度剩余天数 & 已过天数
        long totalDays   = java.time.temporal.ChronoUnit.DAYS.between(start, end) + 1;
        long passedDays  = java.time.temporal.ChronoUnit.DAYS.between(start, today.isBefore(end) ? today : end) + 1;

        List<String> groups = Arrays.asList("礼盒", "生鲜", "熟食", "新品", "合计");
        List<Map<String, Object>> categoryList = new ArrayList<>();
        for (String group : groups) {
            BigDecimal target = targetMap.getOrDefault(group, BigDecimal.ZERO);
            BigDecimal actual = actualMap.getOrDefault(group, BigDecimal.ZERO);
            BigDecimal gap    = actual.subtract(target);
            BigDecimal rate   = target.compareTo(BigDecimal.ZERO) > 0
                    ? actual.divide(target, 4, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            // 时间进度期望完成率
            BigDecimal timeProgress = BigDecimal.valueOf(passedDays)
                    .divide(BigDecimal.valueOf(totalDays), 4, RoundingMode.HALF_UP);

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("group", group);
            item.put("target", target);
            item.put("actual", actual);
            item.put("gap", gap);
            item.put("achievementRate", rate);
            item.put("timeProgress", timeProgress);
            // 超前/落后
            item.put("status", rate.compareTo(timeProgress) >= 0 ? "ahead" : "behind");
            categoryList.add(item);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("fiscalYear", fiscalYear);
        result.put("fyStart", start.toString());
        result.put("fyEnd", end.toString());
        result.put("latestDate", latestDate != null ? latestDate.toString() : null);
        result.put("passedDays", passedDays);
        result.put("totalDays", totalDays);
        result.put("timeProgress", BigDecimal.valueOf(passedDays)
                .divide(BigDecimal.valueOf(totalDays), 4, RoundingMode.HALF_UP));
        result.put("categories", categoryList);

        return result;
    }

    @Override
    public List<Map<String, Object>> getDrilldownData(
            int fiscalYear, int timeLevel, String parentKey,
            String channelCode, String budgetGroup) {

        // 确定上级时间范围
        LocalDate[] range = resolveParentRange(timeLevel, parentKey);
        if (range == null) return Collections.emptyList();
        LocalDate parentStart = range[0];
        LocalDate parentEnd   = range[1];
        LocalDate actualEnd   = LocalDate.now().isBefore(parentEnd) ? LocalDate.now() : parentEnd;

        // 子时间单元列表
        List<Map<String, Object>> subPeriods = buildSubPeriods(timeLevel, parentStart, parentEnd);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> period : subPeriods) {
            LocalDate ps = (LocalDate) period.get("start");
            LocalDate pe = (LocalDate) period.get("end");
            String    tk = (String) period.get("timeKey");

            // 预算目标
            List<Map<String, Object>> targets = budgetTargetMapper.sumTargets(
                    fiscalYear, timeLevel, ps, pe,
                    (channelCode == null || channelCode.isEmpty()) ? "ALL" : channelCode,
                    budgetGroup);

            // 实际（截止今天）
            LocalDate ae = actualEnd.isBefore(pe) ? actualEnd : pe;
            List<Map<String, Object>> actuals = ae.isBefore(ps) ? Collections.emptyList()
                    : salesActualMapper.sumByPeriod(ps, ae, channelCode, budgetGroup);

            BigDecimal target = sumAmounts(targets, "targetAmount");
            BigDecimal actual = sumAmounts(actuals, "actualAmount");
            BigDecimal gap    = actual.subtract(target);
            BigDecimal rate   = target.compareTo(BigDecimal.ZERO) > 0
                    ? actual.divide(target, 4, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("timeKey",   tk);
            row.put("label",     period.get("label"));
            row.put("start",     ps.toString());
            row.put("end",       pe.toString());
            row.put("target",    target);
            row.put("actual",    actual);
            row.put("gap",       gap);
            row.put("rate",      rate);
            row.put("hasChild",  timeLevel < 5);  // 天级无子节点
            row.put("isFuture",  ps.isAfter(LocalDate.now()));
            result.add(row);
        }
        return result;
    }

    @Override
    public Map<String, Object> getDailyTrend(
            LocalDate startDate, LocalDate endDate,
            String channelCode, String budgetGroup) {

        List<Map<String, Object>> targets = budgetTargetMapper.getDailyTargets(
                2026, startDate, endDate, channelCode, budgetGroup);
        List<Map<String, Object>> actuals = salesActualMapper.dailyTrend(
                startDate, endDate, channelCode, budgetGroup);

        // 索引实际数据
        Map<String, BigDecimal> actualByDay = new LinkedHashMap<>();
        for (Map<String, Object> a : actuals) {
            String d = a.get("saleDate").toString();
            BigDecimal v = toBigDecimal(a.get("actualAmount"));
            actualByDay.merge(d, v, BigDecimal::add);
        }

        // 构建趋势数组
        List<String> dates = new ArrayList<>();
        List<BigDecimal> targetLine = new ArrayList<>();
        List<BigDecimal> actualLine = new ArrayList<>();
        List<BigDecimal> cumulativeTarget = new ArrayList<>();
        List<BigDecimal> cumulativeActual = new ArrayList<>();
        List<String> dayTypes = new ArrayList<>();
        List<String> festivals = new ArrayList<>();

        BigDecimal cumTarget = BigDecimal.ZERO;
        BigDecimal cumActual = BigDecimal.ZERO;

        // targets 以天为单位
        Map<String, Map<String, Object>> targetByDay = new LinkedHashMap<>();
        for (Map<String, Object> t : targets) {
            String tk = t.get("timeKey") != null ? t.get("timeKey").toString()
                    : t.get("periodStart").toString();
            // 合并同日的不同品类/渠道目标
            targetByDay.merge(tk, t, (existing, newV) -> {
                BigDecimal ev = toBigDecimal(existing.get("targetAmount"));
                BigDecimal nv = toBigDecimal(newV.get("targetAmount"));
                existing.put("targetAmount", ev.add(nv));
                return existing;
            });
        }

        LocalDate d = startDate;
        while (!d.isAfter(endDate)) {
            String dk = d.toString();
            BigDecimal dayTarget = BigDecimal.ZERO;
            String dt = "workday";
            String fest = null;
            if (targetByDay.containsKey(dk)) {
                Map<String, Object> t = targetByDay.get(dk);
                dayTarget = toBigDecimal(t.get("targetAmount"));
                dt   = t.get("dayType") != null ? t.get("dayType").toString() : "workday";
                fest = t.get("festivalName") != null ? t.get("festivalName").toString() : null;
            }
            BigDecimal dayActual = actualByDay.getOrDefault(dk, BigDecimal.ZERO);
            cumTarget = cumTarget.add(dayTarget);
            cumActual = cumActual.add(dayActual);

            dates.add(dk);
            targetLine.add(dayTarget);
            actualLine.add(d.isAfter(LocalDate.now()) ? null : dayActual);
            cumulativeTarget.add(cumTarget);
            cumulativeActual.add(d.isAfter(LocalDate.now()) ? null : cumActual);
            dayTypes.add(dt);
            festivals.add(fest);

            d = d.plusDays(1);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("dates", dates);
        result.put("targetLine", targetLine);
        result.put("actualLine", actualLine);
        result.put("cumulativeTarget", cumulativeTarget);
        result.put("cumulativeActual", cumulativeActual);
        result.put("dayTypes", dayTypes);
        result.put("festivals", festivals);
        return result;
    }

    @Override
    public Map<String, Object> getTodaySnapshot(int fiscalYear) {
        LocalDate today = LocalDate.now();
        // 今日目标
        List<Map<String, Object>> todayTargets = budgetTargetMapper.getDailyTargets(
                fiscalYear, today, today, null, null);
        // 今日实际
        List<Map<String, Object>> todayActuals = salesActualMapper.sumByPeriod(
                today, today, null, null);
        // 本月至今
        LocalDate monthStart = today.withDayOfMonth(1);
        // 财务月实际月份
        List<Map<String, Object>> mtdActuals = salesActualMapper.sumByPeriod(
                monthStart, today, null, null);
        // 年累计
        List<Map<String, Object>> ytdActuals = salesActualMapper.sumByPeriod(
                FY2026_START, today, null, null);

        Map<String, Object> snap = new LinkedHashMap<>();
        snap.put("date", today.toString());
        snap.put("todayTarget", sumAmounts(todayTargets, "targetAmount"));
        snap.put("todayActual", sumAmounts(todayActuals, "actualAmount"));
        snap.put("mtdActual",   sumAmounts(mtdActuals,   "actualAmount"));
        snap.put("ytdActual",   sumAmounts(ytdActuals,   "actualAmount"));

        BigDecimal todayT = sumAmounts(todayTargets, "targetAmount");
        BigDecimal todayA = sumAmounts(todayActuals, "actualAmount");
        snap.put("todayRate", todayT.compareTo(BigDecimal.ZERO) > 0
                ? todayA.divide(todayT, 4, RoundingMode.HALF_UP) : BigDecimal.ZERO);
        return snap;
    }

    @Override
    public List<Map<String, Object>> getChannelRanking(int fiscalYear, String timeScope) {
        LocalDate[] range = timeScopeToRange(timeScope);
        String[] channels = {"KXL","BJL","QNL","HBL","NHL","DS","TM"};
        Map<String,String> nameMap = Map.of(
                "KXL","克西路店","BJL","北京路店","QNL","青年路店",
                "HBL","河北路店","NHL","南湖店","DS","私域+抖音","TM","天猫京东");

        List<Map<String,Object>> list = new ArrayList<>();
        for (String ch : channels) {
            List<Map<String,Object>> t = budgetTargetMapper.sumTargets(
                    fiscalYear, 1, FY2026_START, FY2026_END, ch, null);
            List<Map<String,Object>> a = salesActualMapper.sumByPeriod(
                    range[0], range[1], ch, null);
            BigDecimal target = sumAmounts(t, "targetAmount");
            BigDecimal actual = sumAmounts(a, "actualAmount");
            BigDecimal rate   = target.compareTo(BigDecimal.ZERO) > 0
                    ? actual.divide(target, 4, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            Map<String,Object> row = new LinkedHashMap<>();
            row.put("channelCode", ch);
            row.put("channelName", nameMap.getOrDefault(ch, ch));
            row.put("target", target);
            row.put("actual", actual);
            row.put("rate",   rate);
            list.add(row);
        }
        list.sort((a, b) -> ((BigDecimal)b.get("rate")).compareTo((BigDecimal)a.get("rate")));
        return list;
    }

    @Override
    public List<Map<String, Object>> getCategoryRanking(int fiscalYear, String timeScope) {
        LocalDate[] range = timeScopeToRange(timeScope);
        String[] groups = {"礼盒","生鲜","熟食","新品"};
        List<Map<String,Object>> list = new ArrayList<>();
        for (String g : groups) {
            List<Map<String,Object>> t = budgetTargetMapper.sumTargets(
                    fiscalYear, 1, FY2026_START, FY2026_END, "ALL", g);
            List<Map<String,Object>> a = salesActualMapper.sumByPeriod(
                    range[0], range[1], null, g);
            BigDecimal target = sumAmounts(t, "targetAmount");
            BigDecimal actual = sumAmounts(a, "actualAmount");
            BigDecimal rate   = target.compareTo(BigDecimal.ZERO) > 0
                    ? actual.divide(target, 4, RoundingMode.HALF_UP) : BigDecimal.ZERO;
            Map<String,Object> row = new LinkedHashMap<>();
            row.put("group",  g);
            row.put("target", target);
            row.put("actual", actual);
            row.put("rate",   rate);
            list.add(row);
        }
        list.sort((a, b) -> ((BigDecimal)b.get("rate")).compareTo((BigDecimal)a.get("rate")));
        return list;
    }

    // ── 工具方法 ─────────────────────────────────────────────
    private Map<String, BigDecimal> toGroupMap(List<Map<String, Object>> rows,
                                                String keyField, String valField) {
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String k = row.get(keyField) != null ? row.get(keyField).toString() : "ALL";
            map.merge(k, toBigDecimal(row.get(valField)), BigDecimal::add);
        }
        return map;
    }

    private BigDecimal sumAmounts(List<Map<String, Object>> rows, String field) {
        return rows.stream()
                .map(r -> toBigDecimal(r.get(field)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal toBigDecimal(Object v) {
        if (v == null) return BigDecimal.ZERO;
        try { return new BigDecimal(v.toString()); }
        catch (Exception e) { return BigDecimal.ZERO; }
    }

    /** 根据下钻层级和父Key确定日期范围 */
    private LocalDate[] resolveParentRange(int childLevel, String parentKey) {
        if (parentKey == null || parentKey.equals("2026")) {
            return new LocalDate[]{FY2026_START, FY2026_END};
        }
        // 季度 e.g. 2026Q1
        if (parentKey.contains("Q")) {
            return QUARTER_RANGE.get(parentKey);
        }
        // 月份 e.g. 2026-03
        if (parentKey.matches("\\d{4}-\\d{2}")) {
            int year  = Integer.parseInt(parentKey.substring(0, 4));
            int month = Integer.parseInt(parentKey.substring(5, 7));
            LocalDate ms = LocalDate.of(year, month, 1);
            LocalDate me = ms.withDayOfMonth(ms.lengthOfMonth());
            return new LocalDate[]{ms, me};
        }
        // 周 e.g. 2026W01 — 从数据库查
        return new LocalDate[]{FY2026_START, FY2026_END};
    }

    /** 构建子时间单元列表 */
    private List<Map<String, Object>> buildSubPeriods(int childLevel, LocalDate start, LocalDate end) {
        List<Map<String, Object>> list = new ArrayList<>();
        if (childLevel == 2) {
            // 展开为季度
            for (Map.Entry<String, LocalDate[]> e : QUARTER_RANGE.entrySet()) {
                LocalDate[] r = e.getValue();
                if (!r[0].isAfter(end) && !r[1].isBefore(start)) {
                    Map<String,Object> m = new LinkedHashMap<>();
                    m.put("timeKey", e.getKey());
                    m.put("label", e.getKey().replace("2026Q","Q").concat("季度"));
                    m.put("start", r[0].isBefore(start) ? start : r[0]);
                    m.put("end",   r[1].isAfter(end)    ? end   : r[1]);
                    list.add(m);
                }
            }
        } else if (childLevel == 3) {
            // 展开为月
            LocalDate d = start.withDayOfMonth(1);
            while (!d.isAfter(end)) {
                LocalDate me = d.withDayOfMonth(d.lengthOfMonth());
                Map<String,Object> m = new LinkedHashMap<>();
                String tk = String.format("%d-%02d", d.getYear(), d.getMonthValue());
                m.put("timeKey", tk);
                m.put("label",   d.getMonthValue() + "月");
                m.put("start",   d.isBefore(start) ? start : d);
                m.put("end",     me.isAfter(end)   ? end   : me);
                list.add(m);
                d = d.plusMonths(1);
            }
        } else if (childLevel == 4) {
            // 展开为周（7天一组）
            LocalDate d = start;
            int weekNum = 1;
            while (!d.isAfter(end)) {
                LocalDate we = d.plusDays(6);
                if (we.isAfter(end)) we = end;
                Map<String,Object> m = new LinkedHashMap<>();
                m.put("timeKey", String.format("%dW%02d", 2026, weekNum));
                m.put("label",   "第" + weekNum + "周 " + d + "~" + we);
                m.put("start",   d);
                m.put("end",     we);
                list.add(m);
                d = we.plusDays(1);
                weekNum++;
            }
        } else if (childLevel == 5) {
            // 展开为天
            LocalDate d = start;
            while (!d.isAfter(end)) {
                Map<String,Object> m = new LinkedHashMap<>();
                m.put("timeKey", d.toString());
                m.put("label",   d.getMonthValue() + "/" + d.getDayOfMonth());
                m.put("start",   d);
                m.put("end",     d);
                list.add(m);
                d = d.plusDays(1);
            }
        }
        return list;
    }

    private LocalDate[] timeScopeToRange(String scope) {
        LocalDate today = LocalDate.now();
        if ("month".equals(scope)) {
            return new LocalDate[]{today.withDayOfMonth(1), today};
        } else if ("quarter".equals(scope)) {
            // 当前财务季度
            for (LocalDate[] r : QUARTER_RANGE.values()) {
                if (!today.isBefore(r[0]) && !today.isAfter(r[1])) return new LocalDate[]{r[0], today};
            }
        }
        // 默认年累计
        return new LocalDate[]{FY2026_START, today};
    }

    // ── 渠道×品类矩阵 ──────────────────────────────────────────
    @Override
    public Map<String, Object> getMatrix(int fiscalYear, String timeScope) {
        LocalDate[] range = timeScopeToRange(timeScope);
        LocalDate start = range[0], end = range[1];

        // 目标矩阵
        List<Map<String, Object>> targets = budgetTargetMapper.getMatrixTargets(
                fiscalYear, 3, FY2026_START, FY2026_END);
        // 实际矩阵
        List<Map<String, Object>> actuals = salesActualMapper.matrixActual(start, end);

        // 构建 targetMap: "KXL|礼盒" -> amount
        Map<String, BigDecimal> targetMap = new LinkedHashMap<>();
        for (Map<String, Object> t : targets) {
            String k = t.get("channelCode") + "|" + t.get("budgetGroup");
            targetMap.merge(k, toBigDecimal(t.get("targetAmount")), BigDecimal::add);
        }
        Map<String, BigDecimal> actualMap = new LinkedHashMap<>();
        for (Map<String, Object> a : actuals) {
            String k = a.get("channelCode") + "|" + a.get("budgetGroup");
            actualMap.merge(k, toBigDecimal(a.get("actualAmount")), BigDecimal::add);
        }

        String[] channels = {"KXL","BJL","QNL","HBL","NHL","DS","TM"};
        Map<String,String> nameMap = Map.of(
                "KXL","克西路","BJL","北京路","QNL","青年路",
                "HBL","河北路","NHL","南湖","DS","私域+抖音","TM","天猫京东");
        // groups 必须与数据库 budget_group 字段值一致（英文），否则无法匹配 targetMap/actualMap
        String[] groups = {"gift","fresh","cooked","newprod"};

        // 构建矩阵数据（扁平格式：gift_target/gift_actual/gift_rate，同时保留 cells 数组）
        List<Map<String,Object>> rows = new ArrayList<>();
        for (String ch : channels) {
            Map<String,Object> row = new LinkedHashMap<>();
            row.put("channelCode", ch);
            row.put("channelName", nameMap.getOrDefault(ch, ch));
            row.put("channel", nameMap.getOrDefault(ch, ch));  // 前端读 t.channel
            List<Map<String,Object>> cells = new ArrayList<>();
            BigDecimal rowTarget = BigDecimal.ZERO, rowActual = BigDecimal.ZERO;
            for (String g : groups) {
                String k = ch + "|" + g;
                BigDecimal t = targetMap.getOrDefault(k, BigDecimal.ZERO);
                BigDecimal a = actualMap.getOrDefault(k, BigDecimal.ZERO);
                BigDecimal rate = t.compareTo(BigDecimal.ZERO) > 0
                        ? a.divide(t, 4, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO;
                // 扁平格式：前端用 t["gift_target"] 方式读取
                row.put(g + "_target", t);
                row.put(g + "_actual", a);
                row.put(g + "_rate", rate);
                // cells 数组格式（兼容）
                Map<String,Object> cell = new LinkedHashMap<>();
                cell.put("group", g);
                cell.put("target", t);
                cell.put("actual", a);
                cell.put("rate", rate);
                cell.put("status", rate.doubleValue() >= 1.05 ? "超额"
                        : rate.doubleValue() >= 0.9 ? "正常" : "预警");
                cells.add(cell);
                rowTarget = rowTarget.add(t);
                rowActual = rowActual.add(a);
            }
            row.put("cells", cells);
            row.put("rowTarget", rowTarget);
            row.put("rowActual", rowActual);
            row.put("totalTarget", rowTarget);   // 前端也用 totalTarget
            row.put("totalActual", rowActual);
            BigDecimal rowRate = rowTarget.compareTo(BigDecimal.ZERO) > 0
                    ? rowActual.divide(rowTarget, 4, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO;
            row.put("rowRate", rowRate);
            row.put("totalRate", rowRate);        // 前端也用 totalRate
            rows.add(row);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("timeScope", timeScope);
        result.put("startDate", start.toString());
        result.put("endDate", end.toString());
        result.put("channels", channels);
        result.put("groups", groups);
        result.put("rows", rows);
        return result;
    }

    // ── SKU穿透 ────────────────────────────────────────────────
    // SKU名称映射
    private static final Map<String, String> SKU_NAME = Map.ofEntries(
        Map.entry("50044","金羯羊-全羊"),  Map.entry("50010","追风驹俐-全羊"),
        Map.entry("50001","冰碴驹俐-全羊"), Map.entry("50006","小羯羊-全羊"),
        Map.entry("50045","乳羔羊-全羊-南疆"), Map.entry("50007","乳羔羊-全羊"),
        Map.entry("50002","冰碴驹俐-精选"), Map.entry("50052","小羯羊精选-羊排"),
        Map.entry("50004","小羯羊-精选"),  Map.entry("50022","小羯羊-羊腿纯肉"),
        Map.entry("50023","乳羔羊-精品羊排"), Map.entry("50003","冰碴驹俐-精品"),
        Map.entry("50005","小羯羊-精品羊腿"), Map.entry("50008","乳羔羊-精品"),
        Map.entry("50054","草膘牛-精选"),  Map.entry("50009","草膘牛-精品")
    );

    @Override
    public List<Map<String, Object>> getSkuDrilldown(int fiscalYear, String budgetGroup) {
        LocalDate today = LocalDate.now();
        // SKU年度目标
        List<Map<String, Object>> targets = budgetTargetMapper.getSkuTargets(fiscalYear, budgetGroup);
        // SKU实际（YTD）
        List<Map<String, Object>> actuals = salesActualMapper.skuActual(FY2026_START, today, budgetGroup);

        Map<String, BigDecimal> actualAmtMap = new LinkedHashMap<>();
        Map<String, BigDecimal> actualQtyMap = new LinkedHashMap<>();
        for (Map<String, Object> a : actuals) {
            String sk = a.get("skuCode") != null ? a.get("skuCode").toString() : "";
            actualAmtMap.merge(sk, toBigDecimal(a.get("actualAmount")), BigDecimal::add);
            actualQtyMap.merge(sk, toBigDecimal(a.get("actualQty")), BigDecimal::add);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> t : targets) {
            String sk = t.get("skuCode") != null ? t.get("skuCode").toString() : "";
            BigDecimal targetAmt = toBigDecimal(t.get("targetAmount"));
            BigDecimal targetQty = toBigDecimal(t.get("targetQty"));
            BigDecimal actualAmt = actualAmtMap.getOrDefault(sk, BigDecimal.ZERO);
            BigDecimal actualQty = actualQtyMap.getOrDefault(sk, BigDecimal.ZERO);
            BigDecimal rateAmt = targetAmt.compareTo(BigDecimal.ZERO) > 0
                    ? actualAmt.divide(targetAmt, 4, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO;
            BigDecimal rateQty = targetQty.compareTo(BigDecimal.ZERO) > 0
                    ? actualQty.divide(targetQty, 4, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO;

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("skuCode", sk);
            row.put("skuName", SKU_NAME.getOrDefault(sk, sk));
            row.put("budgetGroup", t.get("budgetGroup"));
            row.put("targetAmount", targetAmt);
            row.put("targetQty", targetQty);
            row.put("actualAmount", actualAmt);
            row.put("actualQty", actualQty);
            row.put("rateAmount", rateAmt);
            row.put("rateQty", rateQty);
            row.put("status", rateAmt.doubleValue() >= 1.05 ? "超额"
                    : rateAmt.doubleValue() >= 0.9 ? "正常" : "预警");
            result.add(row);
        }
        return result;
    }

    // ── 预警列表 ───────────────────────────────────────────────
    @Override
    public List<Map<String, Object>> getAlertList(int fiscalYear, String timeScope, double threshold) {
        LocalDate[] range = timeScopeToRange(timeScope);
        LocalDate start = range[0], end = range[1];

        List<Map<String, Object>> targets = budgetTargetMapper.getAlertTargets(
                fiscalYear, FY2026_START, FY2026_END);
        List<Map<String, Object>> actuals = salesActualMapper.matrixActual(start, end);

        Map<String, BigDecimal> targetMap = new LinkedHashMap<>();
        for (Map<String, Object> t : targets) {
            String k = t.get("channelCode") + "|" + t.get("budgetGroup");
            targetMap.merge(k, toBigDecimal(t.get("targetAmount")), BigDecimal::add);
        }
        Map<String, BigDecimal> actualMap = new LinkedHashMap<>();
        for (Map<String, Object> a : actuals) {
            String k = a.get("channelCode") + "|" + a.get("budgetGroup");
            actualMap.merge(k, toBigDecimal(a.get("actualAmount")), BigDecimal::add);
        }
        // 时间进度（YTD已过天数/全年天数）
        long totalDays  = java.time.temporal.ChronoUnit.DAYS.between(FY2026_START, FY2026_END) + 1;
        long passedDays = java.time.temporal.ChronoUnit.DAYS.between(FY2026_START, end) + 1;
        double timeProgress = (double) passedDays / totalDays;

        List<Map<String, Object>> alerts = new ArrayList<>();
        Map<String,String> chName = Map.of(
                "KXL","克西路","BJL","北京路","QNL","青年路",
                "HBL","河北路","NHL","南湖","DS","私域+抖音","TM","天猫京东");

        for (Map.Entry<String, BigDecimal> e : targetMap.entrySet()) {
            String k = e.getKey();
            BigDecimal t = e.getValue();
            BigDecimal a = actualMap.getOrDefault(k, BigDecimal.ZERO);
            double rate = t.compareTo(BigDecimal.ZERO) > 0
                    ? a.doubleValue() / t.doubleValue() : 0.0;
            if (rate < threshold) {
                String[] parts = k.split("\\|");
                Map<String, Object> alert = new LinkedHashMap<>();
                alert.put("channelCode", parts[0]);
                alert.put("channelName", chName.getOrDefault(parts[0], parts[0]));
                alert.put("budgetGroup", parts.length > 1 ? parts[1] : "");
                alert.put("targetAmount", t);
                alert.put("actualAmount", a);
                alert.put("rate", BigDecimal.valueOf(rate).setScale(4, java.math.RoundingMode.HALF_UP));
                alert.put("timeProgress", BigDecimal.valueOf(timeProgress).setScale(4, java.math.RoundingMode.HALF_UP));
                alert.put("gap", a.subtract(t));
                alert.put("level", rate < 0.7 ? "严重" : rate < 0.85 ? "警告" : "关注");
                alerts.add(alert);
            }
        }
        alerts.sort((a1, b1) -> ((BigDecimal)a1.get("rate")).compareTo((BigDecimal)b1.get("rate")));
        return alerts;
    }
}
