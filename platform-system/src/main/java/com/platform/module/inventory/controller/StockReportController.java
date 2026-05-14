package com.platform.module.inventory.controller;

import com.platform.module.inventory.dto.*;
import com.platform.module.inventory.service.StockReportService;
import com.platform.module.inventory.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 库存报表分析控制器
 *
 * @author platform
 * @since 2026-01-16
 */
@Slf4j
@RestController
@RequestMapping("/inventory/report")
@RequiredArgsConstructor
@Tag(name = "库存报表分析", description = "库存报表分析相关接口")
public class StockReportController {

    private final StockReportService stockReportService;

    @PostMapping("/cost-analysis")
    @Operation(summary = "库存成本分析", description = "分析库存成本，支持按仓库/商品/类别维度统计")
    public StockCostAnalysisVO analyzeCost(@RequestBody @Validated StockCostAnalysisDTO dto) {
        log.info("接收库存成本分析请求: {}", dto);
        return stockReportService.analyzeCost(dto);
    }

    @PostMapping("/distribution")
    @Operation(summary = "库存分布分析", description = "分析库存在各仓库、商品的分布情况")
    public StockDistributionVO analyzeDistribution(@RequestBody @Validated StockDistributionDTO dto) {
        log.info("接收库存分布分析请求: {}", dto);
        return stockReportService.analyzeDistribution(dto);
    }

    @PostMapping("/slow-moving")
    @Operation(summary = "滞销商品分析", description = "识别滞销商品，提供处理建议")
    public SlowMovingProductVO analyzeSlowMoving(@RequestBody @Validated SlowMovingAnalysisDTO dto) {
        log.info("接收滞销商品分析请求: {}", dto);
        return stockReportService.analyzeSlowMoving(dto);
    }

    @GetMapping("/cost-analysis")
    @Operation(summary = "库存成本分析(GET)", description = "快速查询库存成本分析")
    public StockCostAnalysisVO getCostAnalysis(
            @RequestParam(required = false) Long legalEntityId,
            @RequestParam(required = false) String warehouseCode,
            @RequestParam(required = false) String productCode,
            @RequestParam(required = false, defaultValue = "WAREHOUSE") String groupBy) {
        
        StockCostAnalysisDTO dto = new StockCostAnalysisDTO();
        dto.setLegalEntityId(legalEntityId);
        dto.setWarehouseCode(warehouseCode);
        dto.setProductCode(productCode);
        dto.setGroupBy(groupBy);
        
        log.info("接收库存成本分析GET请求: {}", dto);
        return stockReportService.analyzeCost(dto);
    }

    @GetMapping("/distribution")
    @Operation(summary = "库存分布分析(GET)", description = "快速查询库存分布分析")
    public StockDistributionVO getDistribution(
            @RequestParam(required = false) Long legalEntityId,
            @RequestParam(required = false) String warehouseCode,
            @RequestParam(required = false) String productCode,
            @RequestParam(required = false, defaultValue = "BY_WAREHOUSE") String dimension) {
        
        StockDistributionDTO dto = new StockDistributionDTO();
        dto.setLegalEntityId(legalEntityId);
        dto.setWarehouseCode(warehouseCode);
        dto.setProductCode(productCode);
        dto.setDimension(dimension);
        
        log.info("接收库存分布分析GET请求: {}", dto);
        return stockReportService.analyzeDistribution(dto);
    }

    @GetMapping("/slow-moving")
    @Operation(summary = "滞销商品分析(GET)", description = "快速查询滞销商品分析")
    public SlowMovingProductVO getSlowMoving(
            @RequestParam(required = false) Long legalEntityId,
            @RequestParam(required = false) String warehouseCode,
            @RequestParam(required = false, defaultValue = "90") Integer daysThreshold,
            @RequestParam(required = false, defaultValue = "0") Integer minQuantity,
            @RequestParam(required = false, defaultValue = "DAYS") String orderBy,
            @RequestParam(required = false, defaultValue = "DESC") String orderDir) {
        
        SlowMovingAnalysisDTO dto = new SlowMovingAnalysisDTO();
        dto.setLegalEntityId(legalEntityId);
        dto.setWarehouseCode(warehouseCode);
        dto.setDaysThreshold(daysThreshold);
        dto.setMinQuantity(minQuantity);
        dto.setOrderBy(orderBy);
        dto.setOrderDir(orderDir);
        
        log.info("接收滞销商品分析GET请求: {}", dto);
        return stockReportService.analyzeSlowMoving(dto);
    }

    // ========== Phase 2 新增接口 ==========

    @PostMapping("/turnover-analysis")
    @Operation(summary = "库存周转率分析", description = "多维度分析库存周转率，评估周转效率")
    public StockTurnoverAnalysisVO analyzeTurnover(@RequestBody @Validated StockTurnoverAnalysisDTO dto) {
        log.info("接收库存周转率分析请求: {}", dto);
        return stockReportService.analyzeTurnover(dto);
    }

    @GetMapping("/turnover-analysis")
    @Operation(summary = "库存周转率分析(GET)", description = "快速查询库存周转率分析")
    public StockTurnoverAnalysisVO getTurnoverAnalysis(
            @RequestParam(required = false) Long legalEntityId,
            @RequestParam(required = false) String warehouseCode,
            @RequestParam(required = false) String productCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false, defaultValue = "WAREHOUSE") String groupBy) {
        
        StockTurnoverAnalysisDTO dto = new StockTurnoverAnalysisDTO();
        dto.setLegalEntityId(legalEntityId);
        dto.setWarehouseCode(warehouseCode);
        dto.setProductCode(productCode);
        dto.setStartDate(startDate != null ? startDate : LocalDate.now().minusMonths(1));
        dto.setEndDate(endDate != null ? endDate : LocalDate.now());
        dto.setGroupBy(groupBy);
        
        log.info("接收库存周转率分析GET请求: {}", dto);
        return stockReportService.analyzeTurnover(dto);
    }

    @PostMapping("/abc-analysis")
    @Operation(summary = "ABC分类分析", description = "对库存进行ABC分类，识别重点管理商品")
    public AbcAnalysisVO analyzeAbc(@RequestBody @Validated AbcAnalysisDTO dto) {
        log.info("接收ABC分类分析请求: {}", dto);
        return stockReportService.analyzeAbc(dto);
    }

    @GetMapping("/abc-analysis")
    @Operation(summary = "ABC分类分析(GET)", description = "快速查询ABC分类分析")
    public AbcAnalysisVO getAbcAnalysis(
            @RequestParam(required = false) Long legalEntityId,
            @RequestParam(required = false) String warehouseCode,
            @RequestParam(required = false, defaultValue = "VALUE") String dimension,
            @RequestParam(required = false, defaultValue = "70") Integer aPercentage,
            @RequestParam(required = false, defaultValue = "20") Integer bPercentage) {
        
        AbcAnalysisDTO dto = new AbcAnalysisDTO();
        dto.setLegalEntityId(legalEntityId);
        dto.setWarehouseCode(warehouseCode);
        dto.setDimension(dimension);
        dto.setAPercentage(aPercentage);
        dto.setBPercentage(bPercentage);
        
        log.info("接收ABC分类分析GET请求: {}", dto);
        return stockReportService.analyzeAbc(dto);
    }

    @PostMapping("/age-analysis")
    @Operation(summary = "库龄分析", description = "深度分析库存库龄，识别老化库存")
    public StockAgeAnalysisVO analyzeStockAge(@RequestBody @Validated StockAgeAnalysisDTO dto) {
        log.info("接收库龄分析请求: {}", dto);
        return stockReportService.analyzeStockAge(dto);
    }

    @GetMapping("/age-analysis")
    @Operation(summary = "库龄分析(GET)", description = "快速查询库龄分析")
    public StockAgeAnalysisVO getStockAgeAnalysis(
            @RequestParam(required = false) Long legalEntityId,
            @RequestParam(required = false) String warehouseCode,
            @RequestParam(required = false) String productCode,
            @RequestParam(required = false, defaultValue = "AGE_RANGE") String groupBy,
            @RequestParam(required = false, defaultValue = "true") Boolean includeCost) {
        
        StockAgeAnalysisDTO dto = new StockAgeAnalysisDTO();
        dto.setLegalEntityId(legalEntityId);
        dto.setWarehouseCode(warehouseCode);
        dto.setProductCode(productCode);
        dto.setGroupBy(groupBy);
        dto.setIncludeCost(includeCost);
        
        log.info("接收库龄分析GET请求: {}", dto);
        return stockReportService.analyzeStockAge(dto);
    }

    @PostMapping("/forecast")
    @Operation(summary = "库存预测", description = "基于历史数据预测未来库存需求")
    public StockForecastVO forecastStock(@RequestBody @Validated StockForecastDTO dto) {
        log.info("接收库存预测请求: {}", dto);
        return stockReportService.forecastStock(dto);
    }

    @GetMapping("/forecast")
    @Operation(summary = "库存预测(GET)", description = "快速查询库存预测")
    public StockForecastVO getForecast(
            @RequestParam(required = false) Long legalEntityId,
            @RequestParam(required = false) String warehouseCode,
            @RequestParam(required = false) String productCode,
            @RequestParam(required = false, defaultValue = "30") Integer forecastDays,
            @RequestParam(required = false, defaultValue = "90") Integer historyDays,
            @RequestParam(required = false, defaultValue = "WEIGHTED") String method,
            @RequestParam(required = false, defaultValue = "1.5") Double safetyStockMultiplier) {
        
        StockForecastDTO dto = new StockForecastDTO();
        dto.setLegalEntityId(legalEntityId);
        dto.setWarehouseCode(warehouseCode);
        dto.setProductCode(productCode);
        dto.setForecastDays(forecastDays);
        dto.setHistoryDays(historyDays);
        dto.setMethod(method);
        dto.setSafetyStockMultiplier(safetyStockMultiplier);
        
        log.info("接收库存预测GET请求: {}", dto);
        return stockReportService.forecastStock(dto);
    }
}

