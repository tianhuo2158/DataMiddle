package com.platform.module.inventory.mapper;

import com.platform.module.inventory.dto.*;
import com.platform.module.inventory.vo.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 库存报表Mapper接口
 *
 * @author platform
 * @since 2026-01-09
 */
@Mapper
public interface StockReportMapper {

    /**
     * 查询库存日报
     */
    List<StockDailyReportVO> queryDailyReport(@Param("reportDate") LocalDate reportDate,
                                              @Param("warehouseCode") String warehouseCode,
                                              @Param("productCode") String productCode);

    /**
     * 查询库存月报
     */
    List<StockMonthlyReportVO> queryMonthlyReport(@Param("reportMonth") String reportMonth,
                                                   @Param("warehouseCode") String warehouseCode,
                                                   @Param("productCode") String productCode);

    /**
     * 库龄分析
     */
    List<StockAgeAnalysisVO> analyzeStockAge(@Param("warehouseCode") String warehouseCode,
                                              @Param("productCode") String productCode,
                                              @Param("minDays") Integer minDays);

    /**
     * 周转率分析
     */
    List<StockTurnoverReportVO> analyzeTurnover(@Param("startDate") String startDate,
                                                 @Param("endDate") String endDate,
                                                 @Param("warehouseCode") String warehouseCode,
                                                 @Param("productCode") String productCode);

    /**
     * 库存成本分析
     */
    List<Map<String, Object>> selectCostAnalysis(@Param("dto") StockCostAnalysisDTO dto);

    /**
     * 库存分布分析
     */
    List<Map<String, Object>> selectDistributionAnalysis(@Param("dto") StockDistributionDTO dto);

    /**
     * 库存分布汇总
     */
    Map<String, Object> selectDistributionSummary(@Param("dto") StockDistributionDTO dto);

    /**
     * 滞销商品分析
     */
    List<Map<String, Object>> selectSlowMovingProducts(@Param("dto") SlowMovingAnalysisDTO dto);

    // ========== Phase 2 新增方法 ==========

    /**
     * 库存周转率分析（多维度）
     */
    List<Map<String, Object>> selectTurnoverAnalysis(@Param("dto") StockTurnoverAnalysisDTO dto);

    /**
     * 查询周转率分级统计
     */
    Map<String, Object> selectTurnoverGrading(@Param("dto") StockTurnoverAnalysisDTO dto);

    /**
     * ABC分类分析数据
     */
    List<Map<String, Object>> selectAbcAnalysisData(@Param("dto") AbcAnalysisDTO dto);

    /**
     * 库龄深度分析
     */
    List<Map<String, Object>> selectStockAgeDetails(@Param("dto") StockAgeAnalysisDTO dto);

    /**
     * 库龄区间统计
     */
    Map<String, Object> selectAgeRangeStatistics(@Param("dto") StockAgeAnalysisDTO dto);

    /**
     * 查询历史出库数据（用于预测）
     */
    List<Map<String, Object>> selectHistoricalOutbound(@Param("dto") StockForecastDTO dto);

    /**
     * 查询当前库存（用于预测）
     */
    List<Map<String, Object>> selectCurrentStockForForecast(@Param("dto") StockForecastDTO dto);
}
