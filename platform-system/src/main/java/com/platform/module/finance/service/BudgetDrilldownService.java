package com.platform.module.finance.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 销售穿透追踪 Service
 */
public interface BudgetDrilldownService {

    /**
     * 获取年度总览数据（品类×渠道维度）
     * @param fiscalYear 财务年度
     */
    Map<String, Object> getYearOverview(int fiscalYear);

    /**
     * 获取某时间段的进度数据（目标+实际+差距）
     * @param fiscalYear  财务年度
     * @param timeLevel   时间层级：2=季 3=月 4=周 5=天
     * @param parentKey   上级时间标识（如 2026Q1 展开月）
     * @param channelCode 渠道代码（null=全部）
     * @param budgetGroup 品类（null=全部）
     */
    List<Map<String, Object>> getDrilldownData(
            int fiscalYear, int timeLevel, String parentKey,
            String channelCode, String budgetGroup);

    /**
     * 获取每日趋势（目标线 vs 实际线）
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param channelCode 渠道（null=全部）
     * @param budgetGroup 品类（null=全部）
     */
    Map<String, Object> getDailyTrend(
            LocalDate startDate, LocalDate endDate,
            String channelCode, String budgetGroup);

    /**
     * 获取当前进度快照（今天数据）
     */
    Map<String, Object> getTodaySnapshot(int fiscalYear);

    /**
     * 获取渠道进度排行
     */
    List<Map<String, Object>> getChannelRanking(int fiscalYear, String timeScope);

    /**
     * 获取品类进度排行
     */
    List<Map<String, Object>> getCategoryRanking(int fiscalYear, String timeScope);

    /**
     * 多维交叉矩阵：渠道×品类 完成率矩阵
     * @param fiscalYear 财务年度
     * @param timeScope  month/quarter/ytd
     */
    Map<String, Object> getMatrix(int fiscalYear, String timeScope);

    /**
     * SKU穿透：礼盒各SKU完成情况
     */
    List<Map<String, Object>> getSkuDrilldown(int fiscalYear, String budgetGroup);

    /**
     * 预警列表：低完成率的渠道×品类（本月/本季/YTD）
     */
    List<Map<String, Object>> getAlertList(int fiscalYear, String timeScope, double threshold);
}
