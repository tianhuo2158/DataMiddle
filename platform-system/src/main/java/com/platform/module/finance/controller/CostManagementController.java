package com.platform.module.finance.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.finance.dto.WeightedAverageCostDTO;
import com.platform.module.finance.entity.CostRollupResult;
import com.platform.module.finance.entity.CostTransaction;
import com.platform.module.finance.entity.CostVarianceAnalysis;
import com.platform.module.finance.service.CostCalculationService;
import com.platform.module.finance.service.CostRollupService;
import com.platform.module.finance.service.CostVarianceService;
import com.platform.module.finance.vo.CostRollupDetailVO;
import com.platform.module.finance.vo.CostVarianceDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 成本管理 Controller
 * 包含：成本核算、BOM卷积、成本差异分析
 *
 * @author platform
 * @since 2026-03-29
 */
@Slf4j
@RestController
@Tag(name = "成本管理", description = "库存成本核算、BOM成本卷积、成本差异分析")
public class CostManagementController {

    @Autowired
    private CostCalculationService costCalculationService;

    @Autowired
    private CostRollupService costRollupService;

    @Autowired
    private CostVarianceService costVarianceService;

    // ============ 成本核算接口 ============

    @GetMapping("/cost/calculation/current-cost")
    @Operation(summary = "查询当前库存成本（加权平均）")
    public Result<Map<String, Object>> currentCost(
            @RequestParam String productCode,
            @RequestParam(required = false) String warehouseCode,
            @RequestParam(required = false) String legalEntityCode) {
        try {
            WeightedAverageCostDTO costDTO = costCalculationService.calculateWeightedAverageCost(
                    productCode, warehouseCode, legalEntityCode);
            return Result.success("查询成功", buildCostResultMap(costDTO));
        } catch (Exception e) {
            log.error("查询库存成本失败, productCode={}", productCode, e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    private Map<String, Object> buildCostResultMap(WeightedAverageCostDTO dto) {
        Map<String, Object> map = new HashMap<>();
        if (dto != null) {
            map.put("productCode", dto.getProductCode());
            map.put("warehouseCode", dto.getWarehouseCode());
            map.put("legalEntityCode", dto.getLegalEntityCode());
            map.put("unitCost", dto.getWeightedAverageCost());
            map.put("currentQuantity", dto.getCurrentQuantity());
            map.put("totalCost", dto.getCurrentAmount());
            map.put("lastUpdateTime", dto.getCalcTime());
        }
        return map;
    }

    @GetMapping("/cost/calculation/transaction-history")
    @Operation(summary = "查询成本交易历史")
    public Result<List<CostTransaction>> transactionHistory(
            @RequestParam String productCode,
            @RequestParam(required = false) String warehouseCode,
            @RequestParam(required = false) String legalEntityCode,
            @RequestParam(defaultValue = "20") Integer limit) {
        try {
            List<CostTransaction> history = costCalculationService.getCostTransactionHistory(
                    productCode, warehouseCode, legalEntityCode, limit);
            return Result.success("查询成功", history);
        } catch (Exception e) {
            log.error("查询成本交易历史失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ============ BOM成本卷积接口 ============

    @PostMapping("/cost/rollup/calculate")
    @Operation(summary = "计算BOM成本卷积")
    public Result<CostRollupResult> calculateRollup(
            @RequestParam Long productId,
            @RequestParam(required = false) Long legalEntityId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate calculationDate) {
        try {
            if (calculationDate == null) calculationDate = LocalDate.now();
            if (legalEntityId == null) legalEntityId = 1L;
            CostRollupResult result = costRollupService.calculateProductCost(productId, legalEntityId, calculationDate);
            return Result.success("计算完成", result);
        } catch (Exception e) {
            log.error("BOM成本卷积计算失败, productId={}", productId, e);
            return Result.fail("计算失败: " + e.getMessage());
        }
    }

    @GetMapping("/cost/rollup/detail")
    @Operation(summary = "查询BOM成本卷积详情")
    public Result<CostRollupDetailVO> rollupDetail(
            @RequestParam Long productId,
            @RequestParam(required = false) Long legalEntityId) {
        try {
            if (legalEntityId == null) legalEntityId = 1L;
            CostRollupDetailVO detail = costRollupService.getCostRollupDetail(productId, legalEntityId);
            return Result.success("查询成功", detail);
        } catch (Exception e) {
            log.error("查询BOM卷积详情失败, productId={}", productId, e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ============ 成本差异分析接口 ============

    @GetMapping("/cost/variance/page")
    @Operation(summary = "分页查询成本差异分析")
    public Result<IPage<CostVarianceAnalysis>> variancePage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String productCode,
            @RequestParam(required = false) String varianceType,
            @RequestParam(required = false) String legalEntityCode) {
        try {
            Page<CostVarianceAnalysis> page = new Page<>(pageNum, pageSize);
            IPage<CostVarianceAnalysis> result = costVarianceService.pageList(
                    page, productCode, varianceType, legalEntityCode);
            return Result.success("查询成功", result);
        } catch (Exception e) {
            log.error("分页查询差异分析失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/cost/variance/detail/{id}")
    @Operation(summary = "查询差异分析详情")
    public Result<CostVarianceDetailVO> varianceDetail(@PathVariable Long id) {
        try {
            CostVarianceDetailVO detail = costVarianceService.getVarianceDetail(id);
            return Result.success("查询成功", detail);
        } catch (Exception e) {
            log.error("查询差异详情失败, id={}", id, e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/cost/variance/trend")
    @Operation(summary = "获取差异趋势（近N天）")
    public Result<List<CostVarianceAnalysis>> varianceTrend(
            @RequestParam(required = false) String productCode,
            @RequestParam(required = false) String legalEntityCode,
            @RequestParam(defaultValue = "30") Integer days) {
        try {
            List<CostVarianceAnalysis> trend = costVarianceService.getVarianceTrend(
                    productCode, legalEntityCode, days);
            return Result.success("查询成功", trend);
        } catch (Exception e) {
            log.error("查询差异趋势失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @PostMapping("/cost/variance/batch-calculate")
    @Operation(summary = "批量计算成本差异")
    public Result<Void> batchCalculateVariance(
            @RequestParam(required = false) String legalEntityCode,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        try {
            if (startTime == null) startTime = LocalDateTime.now().minusDays(30);
            if (endTime == null) endTime = LocalDateTime.now();
            costVarianceService.batchCalculateVariance(legalEntityCode, startTime, endTime);
            return Result.success("差异计算完成", null);
        } catch (Exception e) {
            log.error("批量计算差异失败", e);
            return Result.fail("计算失败: " + e.getMessage());
        }
    }
}
