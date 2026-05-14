package com.platform.module.inventory.service.impl;

import com.platform.module.inventory.dto.*;
import com.platform.module.inventory.mapper.StockReportMapper;
import com.platform.module.inventory.service.StockReportService;
import com.platform.module.inventory.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 库存报表服务实现
 *
 * @author platform
 * @since 2026-01-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockReportServiceImpl implements StockReportService {

    private final StockReportMapper stockReportMapper;

    @Override
    public StockReportVO generateDailyReport(LocalDate reportDate, Long warehouseId, Long legalEntityId) {
        // TODO: 实现日报生成
        log.warn("generateDailyReport not implemented yet");
        return new StockReportVO();
    }

    @Override
    public StockReportVO generateMonthlyReport(Integer year, Integer month, Long warehouseId, Long legalEntityId) {
        // TODO: 实现月报生成
        log.warn("generateMonthlyReport not implemented yet");
        return new StockReportVO();
    }

    @Override
    public BigDecimal calculateTurnoverRate(LocalDate startDate, LocalDate endDate, Long warehouseId, Long legalEntityId) {
        // TODO: 实现周转率计算
        log.warn("calculateTurnoverRate not implemented yet");
        return BigDecimal.ZERO;
    }

    @Override
    public List<StockReportVO.StockAgeDistribution> analyzeAgeDistribution(Long warehouseId, Long legalEntityId) {
        // TODO: 实现库龄分析
        log.warn("analyzeAgeDistribution not implemented yet");
        return new ArrayList<>();
    }

    @Override
    public byte[] exportToExcel(StockReportVO report) {
        // TODO: 实现Excel导出
        log.warn("exportToExcel not implemented yet");
        return new byte[0];
    }

    @Override
    public StockCostAnalysisVO analyzeCost(StockCostAnalysisDTO dto) {
        log.info("执行库存成本分析, 查询条件: {}", dto);
        
        StockCostAnalysisVO result = new StockCostAnalysisVO();
        
        // 查询成本明细数据
        List<Map<String, Object>> costData = stockReportMapper.selectCostAnalysis(dto);
        
        if (costData.isEmpty()) {
            result.setTotalCost(BigDecimal.ZERO);
            result.setTotalQuantity(0);
            result.setAvgUnitCost(BigDecimal.ZERO);
            result.setDetails(new ArrayList<>());
            return result;
        }
        
        // 计算汇总数据
        BigDecimal totalCost = BigDecimal.ZERO;
        Integer totalQuantity = 0;
        List<StockCostAnalysisVO.CostDetail> details = new ArrayList<>();
        
        for (Map<String, Object> data : costData) {
            StockCostAnalysisVO.CostDetail detail = new StockCostAnalysisVO.CostDetail();
            detail.setDimensionName(getString(data, "dimension_name"));
            detail.setDimensionCode(getString(data, "dimension_code"));
            detail.setQuantity(getInteger(data, "quantity"));
            detail.setCost(getBigDecimal(data, "cost"));
            
            totalCost = totalCost.add(detail.getCost());
            totalQuantity += detail.getQuantity();
            
            // 计算平均单位成本
            if (detail.getQuantity() > 0) {
                detail.setAvgUnitCost(detail.getCost().divide(
                    BigDecimal.valueOf(detail.getQuantity()), 2, RoundingMode.HALF_UP));
            } else {
                detail.setAvgUnitCost(BigDecimal.ZERO);
            }
            
            details.add(detail);
        }
        
        // 计算成本占比
        for (StockCostAnalysisVO.CostDetail detail : details) {
            if (totalCost.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal ratio = detail.getCost()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(totalCost, 2, RoundingMode.HALF_UP);
                detail.setCostRatio(ratio);
            } else {
                detail.setCostRatio(BigDecimal.ZERO);
            }
        }
        
        // 设置汇总结果
        result.setTotalCost(totalCost);
        result.setTotalQuantity(totalQuantity);
        if (totalQuantity > 0) {
            result.setAvgUnitCost(totalCost.divide(
                BigDecimal.valueOf(totalQuantity), 2, RoundingMode.HALF_UP));
        } else {
            result.setAvgUnitCost(BigDecimal.ZERO);
        }
        result.setDetails(details);
        
        log.info("库存成本分析完成, 总成本: {}, 总数量: {}", totalCost, totalQuantity);
        return result;
    }

    @Override
    public StockDistributionVO analyzeDistribution(StockDistributionDTO dto) {
        log.info("执行库存分布分析, 查询条件: {}", dto);
        
        StockDistributionVO result = new StockDistributionVO();
        
        // 查询分布数据
        List<Map<String, Object>> distributionData = stockReportMapper.selectDistributionAnalysis(dto);
        
        if (distributionData.isEmpty()) {
            result.setTotalQuantity(0);
            result.setWarehouseCount(0);
            result.setProductCount(0);
            result.setDetails(new ArrayList<>());
            return result;
        }
        
        // 计算汇总数据
        Integer totalQuantity = 0;
        List<StockDistributionVO.DistributionDetail> details = new ArrayList<>();
        
        for (Map<String, Object> data : distributionData) {
            StockDistributionVO.DistributionDetail detail = new StockDistributionVO.DistributionDetail();
            detail.setDimensionName(getString(data, "dimension_name"));
            detail.setDimensionCode(getString(data, "dimension_code"));
            detail.setQuantity(getInteger(data, "total_quantity"));
            detail.setAvailableQty(getInteger(data, "available_qty"));
            detail.setLockedQty(getInteger(data, "locked_qty"));
            detail.setInTransitQty(getInteger(data, "in_transit_qty"));
            
            totalQuantity += detail.getQuantity();
            details.add(detail);
        }
        
        // 计算数量占比
        for (StockDistributionVO.DistributionDetail detail : details) {
            if (totalQuantity > 0) {
                double ratio = (double) detail.getQuantity() * 100 / totalQuantity;
                detail.setQuantityRatio(Math.round(ratio * 100.0) / 100.0);
            } else {
                detail.setQuantityRatio(0.0);
            }
        }
        
        // 查询仓库和商品种类数
        Map<String, Object> summary = stockReportMapper.selectDistributionSummary(dto);
        
        result.setTotalQuantity(totalQuantity);
        result.setWarehouseCount(getInteger(summary, "warehouse_count"));
        result.setProductCount(getInteger(summary, "product_count"));
        result.setDetails(details);
        
        log.info("库存分布分析完成, 总数量: {}, 仓库数: {}, 商品种类: {}", 
            totalQuantity, result.getWarehouseCount(), result.getProductCount());
        return result;
    }

    @Override
    public SlowMovingProductVO analyzeSlowMoving(SlowMovingAnalysisDTO dto) {
        log.info("执行滞销商品分析, 查询条件: {}", dto);
        
        SlowMovingProductVO result = new SlowMovingProductVO();
        
        // 查询滞销商品数据
        List<Map<String, Object>> slowMovingData = stockReportMapper.selectSlowMovingProducts(dto);
        
        if (slowMovingData.isEmpty()) {
            result.setTotalCount(0);
            result.setTotalQuantity(0);
            result.setTotalCost(BigDecimal.ZERO);
            result.setDetails(new ArrayList<>());
            return result;
        }
        
        // 计算汇总数据
        Integer totalQuantity = 0;
        BigDecimal totalCost = BigDecimal.ZERO;
        List<SlowMovingProductVO.SlowMovingDetail> details = new ArrayList<>();
        
        for (Map<String, Object> data : slowMovingData) {
            SlowMovingProductVO.SlowMovingDetail detail = new SlowMovingProductVO.SlowMovingDetail();
            detail.setProductCode(getString(data, "product_code"));
            detail.setProductName(getString(data, "product_name"));
            detail.setWarehouseCode(getString(data, "warehouse_code"));
            detail.setWarehouseName(getString(data, "warehouse_name"));
            detail.setQuantity(getInteger(data, "quantity"));
            detail.setCost(getBigDecimal(data, "cost"));
            
            // 计算滞销天数
            Object lastOutboundObj = data.get("last_outbound_time");
            if (lastOutboundObj != null) {
                LocalDateTime lastOutbound = (LocalDateTime) lastOutboundObj;
                detail.setLastOutboundTime(lastOutbound);
                long days = ChronoUnit.DAYS.between(lastOutbound, LocalDateTime.now());
                detail.setSlowMovingDays((int) days);
            } else {
                detail.setSlowMovingDays(dto.getDaysThreshold());
            }
            
            // 评估风险等级和处理建议
            evaluateRiskAndSuggestion(detail, dto.getDaysThreshold());
            
            totalQuantity += detail.getQuantity();
            totalCost = totalCost.add(detail.getCost());
            details.add(detail);
        }
        
        result.setTotalCount(details.size());
        result.setTotalQuantity(totalQuantity);
        result.setTotalCost(totalCost);
        result.setDetails(details);
        
        log.info("滞销商品分析完成, 滞销商品数: {}, 总数量: {}, 总成本: {}", 
            details.size(), totalQuantity, totalCost);
        return result;
    }

    /**
     * 评估风险等级和处理建议
     */
    private void evaluateRiskAndSuggestion(SlowMovingProductVO.SlowMovingDetail detail, int threshold) {
        int days = detail.getSlowMovingDays();
        
        if (days >= threshold * 2) {
            detail.setRiskLevel("HIGH");
            detail.setSuggestion("建议立即促销或清仓处理，避免库存积压");
        } else if (days >= threshold * 1.5) {
            detail.setRiskLevel("MEDIUM");
            detail.setSuggestion("建议开展促销活动，加快库存周转");
        } else {
            detail.setRiskLevel("LOW");
            detail.setSuggestion("关注销售趋势，适当调整库存策略");
        }
    }

    // 辅助方法
    private String getString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : "";
    }

    private Integer getInteger(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return 0;
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return 0;
    }

    private BigDecimal getBigDecimal(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        return BigDecimal.ZERO;
    }

    // ========== Phase 2 新增方法实现 ==========

    @Override
    public StockTurnoverAnalysisVO analyzeTurnover(StockTurnoverAnalysisDTO dto) {
        log.info("执行库存周转率分析, 查询条件: {}", dto);
        
        StockTurnoverAnalysisVO result = new StockTurnoverAnalysisVO();
        result.setStartDate(dto.getStartDate());
        result.setEndDate(dto.getEndDate());
        
        long days = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1;
        result.setTotalDays((int) days);
        
        // 查询周转率数据
        List<Map<String, Object>> turnoverData = stockReportMapper.selectTurnoverAnalysis(dto);
        
        if (turnoverData.isEmpty()) {
            result.setOverallTurnoverRate(BigDecimal.ZERO);
            result.setOverallTurnoverDays(BigDecimal.ZERO);
            result.setDetails(new ArrayList<>());
            return result;
        }
        
        List<StockTurnoverAnalysisVO.TurnoverDetail> details = new ArrayList<>();
        BigDecimal totalTurnoverRate = BigDecimal.ZERO;
        
        for (Map<String, Object> data : turnoverData) {
            StockTurnoverAnalysisVO.TurnoverDetail detail = new StockTurnoverAnalysisVO.TurnoverDetail();
            detail.setDimensionName(getString(data, "dimension_name"));
            detail.setDimensionCode(getString(data, "dimension_code"));
            detail.setAvgStock(getBigDecimal(data, "avg_stock"));
            detail.setAvgStockValue(getBigDecimal(data, "avg_stock_value"));
            detail.setTotalOutQty(getBigDecimal(data, "total_out_qty"));
            detail.setTotalOutValue(getBigDecimal(data, "total_out_value"));
            
            // 计算周转率
            if (detail.getAvgStock().compareTo(BigDecimal.ZERO) > 0) {
                detail.setTurnoverRate(detail.getTotalOutQty()
                    .divide(detail.getAvgStock(), 2, RoundingMode.HALF_UP));
                detail.setTurnoverDays(BigDecimal.valueOf(days)
                    .divide(detail.getTurnoverRate(), 2, RoundingMode.HALF_UP));
            } else {
                detail.setTurnoverRate(BigDecimal.ZERO);
                detail.setTurnoverDays(BigDecimal.ZERO);
            }
            
            // 评估周转等级
            detail.setTurnoverGrade(evaluateTurnoverGrade(detail.getTurnoverRate(), days));
            
            totalTurnoverRate = totalTurnoverRate.add(detail.getTurnoverRate());
            details.add(detail);
        }
        
        // 计算整体平均周转率
        if (!details.isEmpty()) {
            result.setOverallTurnoverRate(totalTurnoverRate.divide(
                BigDecimal.valueOf(details.size()), 2, RoundingMode.HALF_UP));
            if (result.getOverallTurnoverRate().compareTo(BigDecimal.ZERO) > 0) {
                result.setOverallTurnoverDays(BigDecimal.valueOf(days)
                    .divide(result.getOverallTurnoverRate(), 2, RoundingMode.HALF_UP));
            }
        }
        
        // 查询分级统计
        Map<String, Object> grading = stockReportMapper.selectTurnoverGrading(dto);
        StockTurnoverAnalysisVO.TurnoverGrading gradingVO = new StockTurnoverAnalysisVO.TurnoverGrading();
        gradingVO.setFastCount(getInteger(grading, "fast_count"));
        gradingVO.setNormalCount(getInteger(grading, "normal_count"));
        gradingVO.setSlowCount(getInteger(grading, "slow_count"));
        
        int total = gradingVO.getFastCount() + gradingVO.getNormalCount() + gradingVO.getSlowCount();
        if (total > 0) {
            gradingVO.setFastPercentage(BigDecimal.valueOf(gradingVO.getFastCount() * 100.0 / total)
                .setScale(2, RoundingMode.HALF_UP));
            gradingVO.setNormalPercentage(BigDecimal.valueOf(gradingVO.getNormalCount() * 100.0 / total)
                .setScale(2, RoundingMode.HALF_UP));
            gradingVO.setSlowPercentage(BigDecimal.valueOf(gradingVO.getSlowCount() * 100.0 / total)
                .setScale(2, RoundingMode.HALF_UP));
        }
        
        result.setDetails(details);
        result.setGrading(gradingVO);
        
        log.info("周转率分析完成, 平均周转率: {}, 平均周转天数: {}", 
            result.getOverallTurnoverRate(), result.getOverallTurnoverDays());
        return result;
    }

    @Override
    public AbcAnalysisVO analyzeAbc(AbcAnalysisDTO dto) {
        log.info("执行ABC分类分析, 查询条件: {}", dto);
        
        AbcAnalysisVO result = new AbcAnalysisVO();
        result.setDimension(dto.getDimension());
        result.setAPercentage(dto.getAPercentage());
        result.setBPercentage(dto.getBPercentage());
        result.setCPercentage(100 - dto.getAPercentage() - dto.getBPercentage());
        
        // 查询数据并排序
        List<Map<String, Object>> abcData = stockReportMapper.selectAbcAnalysisData(dto);
        
        if (abcData.isEmpty()) {
            result.setTotalProducts(0);
            result.setTotalValue(BigDecimal.ZERO);
            result.setDetails(new ArrayList<>());
            return result;
        }
        
        // 计算总价值
        BigDecimal totalValue = abcData.stream()
            .map(data -> getBigDecimal(data, "value"))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        result.setTotalProducts(abcData.size());
        result.setTotalValue(totalValue);
        
        // 排序并计算累计占比
        List<AbcAnalysisVO.CategoryDetail> details = new ArrayList<>();
        BigDecimal cumulativeValue = BigDecimal.ZERO;
        
        for (int i = 0; i < abcData.size(); i++) {
            Map<String, Object> data = abcData.get(i);
            AbcAnalysisVO.CategoryDetail detail = new AbcAnalysisVO.CategoryDetail();
            detail.setProductCode(getString(data, "product_code"));
            detail.setProductName(getString(data, "product_name"));
            detail.setWarehouseCode(getString(data, "warehouse_code"));
            detail.setWarehouseName(getString(data, "warehouse_name"));
            detail.setQuantity(getBigDecimal(data, "quantity"));
            detail.setValue(getBigDecimal(data, "value"));
            detail.setTurnoverRate(getBigDecimal(data, "turnover_rate"));
            
            // 计算累计占比
            cumulativeValue = cumulativeValue.add(detail.getValue());
            detail.setCumulativePercentage(cumulativeValue
                .multiply(BigDecimal.valueOf(100))
                .divide(totalValue, 2, RoundingMode.HALF_UP));
            
            // ABC分类
            double cumPct = detail.getCumulativePercentage().doubleValue();
            if (cumPct <= dto.getAPercentage()) {
                detail.setAbcClass("A");
                detail.setSuggestion("重点管理，严格控制库存，保证供应");
            } else if (cumPct <= dto.getAPercentage() + dto.getBPercentage()) {
                detail.setAbcClass("B");
                detail.setSuggestion("一般管理，定期检查，适度控制");
            } else {
                detail.setAbcClass("C");
                detail.setSuggestion("简化管理，按需补货，降低库存");
            }
            
            details.add(detail);
        }
        
        // 计算分类汇总
        AbcAnalysisVO.CategorySummary summary = new AbcAnalysisVO.CategorySummary();
        summary.setAClassCount((int) details.stream().filter(d -> "A".equals(d.getAbcClass())).count());
        summary.setBClassCount((int) details.stream().filter(d -> "B".equals(d.getAbcClass())).count());
        summary.setCClassCount((int) details.stream().filter(d -> "C".equals(d.getAbcClass())).count());
        
        summary.setAClassValue(details.stream().filter(d -> "A".equals(d.getAbcClass()))
            .map(AbcAnalysisVO.CategoryDetail::getValue).reduce(BigDecimal.ZERO, BigDecimal::add));
        summary.setBClassValue(details.stream().filter(d -> "B".equals(d.getAbcClass()))
            .map(AbcAnalysisVO.CategoryDetail::getValue).reduce(BigDecimal.ZERO, BigDecimal::add));
        summary.setCClassValue(details.stream().filter(d -> "C".equals(d.getAbcClass()))
            .map(AbcAnalysisVO.CategoryDetail::getValue).reduce(BigDecimal.ZERO, BigDecimal::add));
        
        if (totalValue.compareTo(BigDecimal.ZERO) > 0) {
            summary.setAClassPercentage(summary.getAClassValue()
                .multiply(BigDecimal.valueOf(100)).divide(totalValue, 2, RoundingMode.HALF_UP));
            summary.setBClassPercentage(summary.getBClassValue()
                .multiply(BigDecimal.valueOf(100)).divide(totalValue, 2, RoundingMode.HALF_UP));
            summary.setCClassPercentage(summary.getCClassValue()
                .multiply(BigDecimal.valueOf(100)).divide(totalValue, 2, RoundingMode.HALF_UP));
        }
        
        result.setDetails(details);
        result.setSummary(summary);
        
        log.info("ABC分析完成, A类: {}, B类: {}, C类: {}", 
            summary.getAClassCount(), summary.getBClassCount(), summary.getCClassCount());
        return result;
    }

    @Override
    public StockAgeAnalysisVO analyzeStockAge(StockAgeAnalysisDTO dto) {
        log.info("执行库龄分析, 查询条件: {}", dto);
        
        StockAgeAnalysisVO result = new StockAgeAnalysisVO();
        result.setAnalysisDate(LocalDate.now());
        
        // 查询库龄数据
        List<Map<String, Object>> ageData = stockReportMapper.selectStockAgeDetails(dto);
        
        if (ageData.isEmpty()) {
            result.setTotalQuantity(BigDecimal.ZERO);
            result.setTotalCost(BigDecimal.ZERO);
            result.setAvgAgeDays(BigDecimal.ZERO);
            result.setDetails(new ArrayList<>());
            return result;
        }
        
        List<StockAgeAnalysisVO.AgeDetail> details = new ArrayList<>();
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        BigDecimal weightedAgeDays = BigDecimal.ZERO;
        
        for (Map<String, Object> data : ageData) {
            StockAgeAnalysisVO.AgeDetail detail = new StockAgeAnalysisVO.AgeDetail();
            detail.setDimensionName(getString(data, "dimension_name"));
            detail.setDimensionCode(getString(data, "dimension_code"));
            detail.setQuantity(getBigDecimal(data, "quantity"));
            detail.setCost(getBigDecimal(data, "cost"));
            detail.setAvgAgeDays(getBigDecimal(data, "avg_age_days"));
            detail.setMaxAgeDays(getInteger(data, "max_age_days"));
            detail.setMinAgeDays(getInteger(data, "min_age_days"));
            detail.setAgeRange(determineAgeRange(detail.getAvgAgeDays().intValue()));
            detail.setRiskLevel(evaluateAgeRisk(detail.getAvgAgeDays().intValue()));
            detail.setSuggestion(generateAgeSuggestion(detail.getAvgAgeDays().intValue()));
            
            totalQty = totalQty.add(detail.getQuantity());
            totalCost = totalCost.add(detail.getCost());
            weightedAgeDays = weightedAgeDays.add(
                detail.getAvgAgeDays().multiply(detail.getQuantity()));
            
            details.add(detail);
        }
        
        result.setTotalQuantity(totalQty);
        result.setTotalCost(totalCost);
        if (totalQty.compareTo(BigDecimal.ZERO) > 0) {
            result.setAvgAgeDays(weightedAgeDays.divide(totalQty, 2, RoundingMode.HALF_UP));
        }
        result.setDetails(details);
        
        // 查询库龄区间统计
        Map<String, Object> rangeStats = stockReportMapper.selectAgeRangeStatistics(dto);
        StockAgeAnalysisVO.AgeRangeStatistics statistics = new StockAgeAnalysisVO.AgeRangeStatistics();
        statistics.setQty0To30(getBigDecimal(rangeStats, "qty_0_to_30"));
        statistics.setQty31To60(getBigDecimal(rangeStats, "qty_31_to_60"));
        statistics.setQty61To90(getBigDecimal(rangeStats, "qty_61_to_90"));
        statistics.setQty91To180(getBigDecimal(rangeStats, "qty_91_to_180"));
        statistics.setQtyOver180(getBigDecimal(rangeStats, "qty_over_180"));
        
        if (totalQty.compareTo(BigDecimal.ZERO) > 0) {
            statistics.setPercentage0To30(statistics.getQty0To30()
                .multiply(BigDecimal.valueOf(100)).divide(totalQty, 2, RoundingMode.HALF_UP));
            statistics.setPercentage31To60(statistics.getQty31To60()
                .multiply(BigDecimal.valueOf(100)).divide(totalQty, 2, RoundingMode.HALF_UP));
            statistics.setPercentage61To90(statistics.getQty61To90()
                .multiply(BigDecimal.valueOf(100)).divide(totalQty, 2, RoundingMode.HALF_UP));
            statistics.setPercentage91To180(statistics.getQty91To180()
                .multiply(BigDecimal.valueOf(100)).divide(totalQty, 2, RoundingMode.HALF_UP));
            statistics.setPercentageOver180(statistics.getQtyOver180()
                .multiply(BigDecimal.valueOf(100)).divide(totalQty, 2, RoundingMode.HALF_UP));
        }
        
        result.setRangeStatistics(statistics);
        
        log.info("库龄分析完成, 平均库龄: {} 天", result.getAvgAgeDays());
        return result;
    }

    @Override
    public StockForecastVO forecastStock(StockForecastDTO dto) {
        log.info("执行库存预测, 查询条件: {}", dto);
        
        StockForecastVO result = new StockForecastVO();
        result.setForecastDate(LocalDate.now());
        result.setForecastDays(dto.getForecastDays());
        result.setMethod(dto.getMethod());
        
        // 查询当前库存
        List<Map<String, Object>> currentStock = stockReportMapper.selectCurrentStockForForecast(dto);
        
        // 查询历史出库数据
        List<Map<String, Object>> historicalData = stockReportMapper.selectHistoricalOutbound(dto);
        
        if (currentStock.isEmpty()) {
            result.setCurrentStock(BigDecimal.ZERO);
            result.setForecastDemand(BigDecimal.ZERO);
            result.setSuggestedReplenishment(BigDecimal.ZERO);
            result.setDetails(new ArrayList<>());
            return result;
        }
        
        List<StockForecastVO.ForecastDetail> details = new ArrayList<>();
        BigDecimal totalCurrentStock = BigDecimal.ZERO;
        BigDecimal totalDemand = BigDecimal.ZERO;
        BigDecimal totalReplenishment = BigDecimal.ZERO;
        
        for (Map<String, Object> stock : currentStock) {
            StockForecastVO.ForecastDetail detail = new StockForecastVO.ForecastDetail();
            detail.setProductCode(getString(stock, "product_code"));
            detail.setProductName(getString(stock, "product_name"));
            detail.setWarehouseCode(getString(stock, "warehouse_code"));
            detail.setWarehouseName(getString(stock, "warehouse_name"));
            detail.setCurrentStock(getBigDecimal(stock, "current_stock"));
            detail.setAvailableStock(getBigDecimal(stock, "available_stock"));
            detail.setLockedStock(getBigDecimal(stock, "locked_stock"));
            
            // 计算历史日均出库
            BigDecimal avgDaily = calculateAvgDailyOutbound(
                detail.getProductCode(), detail.getWarehouseCode(), historicalData, dto);
            detail.setAvgDailyOutbound(avgDaily);
            
            // 预测需求
            detail.setForecastDailyDemand(avgDaily);
            detail.setForecastTotalDemand(avgDaily.multiply(BigDecimal.valueOf(dto.getForecastDays())));
            
            // 计算安全库存
            detail.setSafetyStock(avgDaily.multiply(BigDecimal.valueOf(dto.getSafetyStockMultiplier())));
            
            // 计算可用天数
            if (avgDaily.compareTo(BigDecimal.ZERO) > 0) {
                detail.setDaysOfStock((detail.getAvailableStock()
                    .divide(avgDaily, 0, RoundingMode.DOWN)).intValue());
            } else {
                detail.setDaysOfStock(999);
            }
            
            // 预计缺货日期
            if (detail.getDaysOfStock() < dto.getForecastDays()) {
                detail.setExpectedStockoutDate(LocalDate.now().plusDays(detail.getDaysOfStock()));
            }
            
            // 计算建议补货数量
            BigDecimal targetStock = detail.getForecastTotalDemand().add(detail.getSafetyStock());
            BigDecimal suggestedQty = targetStock.subtract(detail.getAvailableStock());
            detail.setSuggestedQty(suggestedQty.max(BigDecimal.ZERO));
            
            // 评估库存状态和优先级
            evaluateStockStatus(detail, dto.getForecastDays());
            
            totalCurrentStock = totalCurrentStock.add(detail.getCurrentStock());
            totalDemand = totalDemand.add(detail.getForecastTotalDemand());
            totalReplenishment = totalReplenishment.add(detail.getSuggestedQty());
            
            details.add(detail);
        }
        
        // 计算汇总
        StockForecastVO.ForecastSummary summary = new StockForecastVO.ForecastSummary();
        summary.setNeedReplenishmentCount((int) details.stream()
            .filter(d -> d.getSuggestedQty().compareTo(BigDecimal.ZERO) > 0).count());
        summary.setSufficientCount((int) details.stream()
            .filter(d -> "SUFFICIENT".equals(d.getStockStatus())).count());
        summary.setWarningCount((int) details.stream()
            .filter(d -> "WARNING".equals(d.getStockStatus())).count());
        summary.setCriticalCount((int) details.stream()
            .filter(d -> "CRITICAL".equals(d.getStockStatus())).count());
        
        if (!details.isEmpty()) {
            summary.setAvgDaysOfStock(BigDecimal.valueOf(
                details.stream().mapToInt(StockForecastVO.ForecastDetail::getDaysOfStock).average().orElse(0)));
        }
        
        result.setCurrentStock(totalCurrentStock);
        result.setForecastDemand(totalDemand);
        result.setSuggestedReplenishment(totalReplenishment);
        result.setDetails(details);
        result.setSummary(summary);
        
        log.info("库存预测完成, 需要补货商品数: {}", summary.getNeedReplenishmentCount());
        return result;
    }

    @Override
    public byte[] exportToPdf(Object report) {
        log.warn("exportToPdf not implemented yet");
        return new byte[0];
    }

    // ========== 辅助方法 ==========

    private String evaluateTurnoverGrade(BigDecimal turnoverRate, long days) {
        double annualRate = turnoverRate.doubleValue() * 365.0 / days;
        if (annualRate >= 12) return "FAST";
        if (annualRate >= 4) return "NORMAL";
        return "SLOW";
    }

    private String determineAgeRange(int days) {
        if (days <= 30) return "0-30天";
        if (days <= 60) return "31-60天";
        if (days <= 90) return "61-90天";
        if (days <= 180) return "91-180天";
        return "180天以上";
    }

    private String evaluateAgeRisk(int days) {
        if (days <= 60) return "LOW";
        if (days <= 120) return "MEDIUM";
        return "HIGH";
    }

    private String generateAgeSuggestion(int days) {
        if (days <= 60) return "库存新鲜，保持正常周转";
        if (days <= 120) return "建议加快销售，避免积压";
        return "库存老化，需要尽快处理";
    }

    private BigDecimal calculateAvgDailyOutbound(String productCode, String warehouseCode,
                                                  List<Map<String, Object>> historicalData,
                                                  StockForecastDTO dto) {
        BigDecimal totalOut = historicalData.stream()
            .filter(d -> productCode.equals(getString(d, "product_code")) 
                && warehouseCode.equals(getString(d, "warehouse_code")))
            .map(d -> getBigDecimal(d, "out_qty"))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return totalOut.divide(BigDecimal.valueOf(dto.getHistoryDays()), 2, RoundingMode.HALF_UP);
    }

    private void evaluateStockStatus(StockForecastVO.ForecastDetail detail, int forecastDays) {
        int daysOfStock = detail.getDaysOfStock();
        
        if (daysOfStock >= forecastDays) {
            detail.setStockStatus("SUFFICIENT");
            detail.setPriority("LOW");
        } else if (daysOfStock >= forecastDays / 2) {
            detail.setStockStatus("WARNING");
            detail.setPriority("MEDIUM");
        } else {
            detail.setStockStatus("CRITICAL");
            detail.setPriority("HIGH");
        }
    }
}
