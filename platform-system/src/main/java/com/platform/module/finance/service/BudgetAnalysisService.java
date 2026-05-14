package com.platform.module.finance.service;

import java.util.List;
import java.util.Map;

/**
 * 预算穿透分析服务接口
 */
public interface BudgetAnalysisService {

    /**
     * 获取所有维度选项（渠道、品类、时间等）
     */
    Map<String, Object> getDimensions();

    /**
     * 年度总览
     */
    Map<String, Object> getYearOverview(Integer year);

    /**
     * 多维度穿透查询
     */
    List<Map<String, Object>> drilldown(Map<String, Object> params);

    /**
     * 每日趋势
     */
    List<Map<String, Object>> getDailyTrend(Integer year, Integer month, Integer channelId, Integer categoryId);

    /**
     * 渠道排名
     */
    List<Map<String, Object>> getChannelRanking(Integer year, Integer month);

    /**
     * 品类排名
     */
    List<Map<String, Object>> getCategoryRanking(Integer year, Integer month);

    /**
     * 今日实时监控
     */
    Map<String, Object> getTodaySnapshot();

    /**
     * KPI 概览（GMV同比环比、线下/线上合计、礼盒/生鲜占比、客单价、月度时间进度）
     */
    Map<String, Object> getKpiOverview(Integer year, Integer month, String channelId, String categoryId);

    /**
     * 平台销售数据（京东/天猫/有赞/抖音/拼多多月度趋势）
     */
    Map<String, Object> getPlatformSales(Integer year, Integer month, String platform);

    /**
     * SKU 销售明细（Top SKU 完成率/同比/环比）
     */
    List<Map<String, Object>> getSkuDetail(Integer year, Integer month, String channelId, String categoryId);
}
