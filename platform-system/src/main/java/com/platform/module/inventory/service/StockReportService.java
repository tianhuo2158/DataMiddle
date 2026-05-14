package com.platform.module.inventory.service;

import com.platform.module.inventory.dto.*;
import com.platform.module.inventory.vo.*;

import java.time.LocalDate;

/**
 * 库存报表服务接口
 *
 * @author platform
 * @since 2026-01-09
 */
public interface StockReportService {

    /**
     * 生成日报
     *
     * @param reportDate    报表日期
     * @param warehouseId   仓库ID (可选)
     * @param legalEntityId 法人主体ID (可选)
     * @return 日报数据
     */
    StockReportVO generateDailyReport(LocalDate reportDate, Long warehouseId, Long legalEntityId);

    /**
     * 生成月报
     *
     * @param year          年份
     * @param month         月份
     * @param warehouseId   仓库ID (可选)
     * @param legalEntityId 法人主体ID (可选)
     * @return 月报数据
     */
    StockReportVO generateMonthlyReport(Integer year, Integer month, Long warehouseId, Long legalEntityId);

    /**
     * 导出报表为Excel
     *
     * @param report 报表数据
     * @return Excel文件字节数组
     */
    byte[] exportToExcel(StockReportVO report);

    /**
     * 计算库存周转率
     *
     * @param startDate     开始日期
     * @param endDate       结束日期
     * @param warehouseId   仓库ID (可选)
     * @param legalEntityId 法人主体ID (可选)
     * @return 周转率
     */
    java.math.BigDecimal calculateTurnoverRate(LocalDate startDate, LocalDate endDate, 
                                                Long warehouseId, Long legalEntityId);

    /**
     * 分析库龄分布
     *
     * @param warehouseId   仓库ID (可选)
     * @param legalEntityId 法人主体ID (可选)
     * @return 库龄分布列表
     */
    java.util.List<StockReportVO.StockAgeDistribution> analyzeAgeDistribution(
            Long warehouseId, Long legalEntityId);

    /**
     * 库存成本分析
     *
     * @param dto 查询条件
     * @return 成本分析结果
     */
    StockCostAnalysisVO analyzeCost(StockCostAnalysisDTO dto);

    /**
     * 库存分布分析
     *
     * @param dto 查询条件
     * @return 分布分析结果
     */
    StockDistributionVO analyzeDistribution(StockDistributionDTO dto);

    /**
     * 滞销商品分析
     *
     * @param dto 查询条件
     * @return 滞销商品分析结果
     */
    SlowMovingProductVO analyzeSlowMoving(SlowMovingAnalysisDTO dto);

    // ========== Phase 2 新增方法 ==========

    /**
     * 库存周转率分析（多维度）
     *
     * @param dto 查询条件
     * @return 周转率分析结果
     */
    StockTurnoverAnalysisVO analyzeTurnover(StockTurnoverAnalysisDTO dto);

    /**
     * ABC分类分析
     *
     * @param dto 查询条件
     * @return ABC分析结果
     */
    AbcAnalysisVO analyzeAbc(AbcAnalysisDTO dto);

    /**
     * 库龄分析（深度）
     *
     * @param dto 查询条件
     * @return 库龄分析结果
     */
    StockAgeAnalysisVO analyzeStockAge(StockAgeAnalysisDTO dto);

    /**
     * 库存预测
     *
     * @param dto 查询条件
     * @return 预测结果
     */
    StockForecastVO forecastStock(StockForecastDTO dto);

    /**
     * 导出报表为PDF
     *
     * @param report 报表数据
     * @return PDF文件字节数组
     */
    byte[] exportToPdf(Object report);
}
