package com.platform.module.finance.controller;

import com.platform.common.result.Result;
import com.platform.module.finance.service.BudgetAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 预算穿透分析 - 多维度BI查询接口
 */
@Tag(name = "预算穿透分析", description = "多维度自由拖拽BI分析")
@RestController
@RequestMapping("/finance/budget-analysis")
public class BudgetAnalysisController {

    @Autowired
    private BudgetAnalysisService budgetAnalysisService;

    @Operation(summary = "获取维度选项", description = "获取渠道、品类、时间等维度选项")
    @GetMapping("/dimensions")
    public Result<Map<String, Object>> getDimensions() {
        return Result.success("获取成功", budgetAnalysisService.getDimensions());
    }

    @Operation(summary = "年度总览", description = "获取年度预算完成情况总览")
    @GetMapping("/year-overview")
    public Result<Map<String, Object>> getYearOverview(
            @Parameter(description = "年份") @RequestParam(defaultValue = "2026") Integer year) {
        return Result.success("获取成功", budgetAnalysisService.getYearOverview(year));
    }

    @Operation(summary = "多维度穿透查询", description = "支持按渠道、品类、时间维度自由组合查询")
    @PostMapping("/drilldown")
    public Result<List<Map<String, Object>>> drilldown(
            @RequestBody Map<String, Object> params) {
        return Result.success("查询成功", budgetAnalysisService.drilldown(params));
    }

    @Operation(summary = "每日趋势", description = "获取每日销售趋势数据")
    @GetMapping("/daily-trend")
    public Result<List<Map<String, Object>>> getDailyTrend(
            @Parameter(description = "年份") @RequestParam(defaultValue = "2026") Integer year,
            @Parameter(description = "月份") @RequestParam(required = false) Integer month,
            @Parameter(description = "渠道ID") @RequestParam(required = false) Integer channelId,
            @Parameter(description = "品类ID") @RequestParam(required = false) Integer categoryId) {
        return Result.success("获取成功", 
            budgetAnalysisService.getDailyTrend(year, month, channelId, categoryId));
    }

    @Operation(summary = "渠道排名", description = "各渠道完成率排名")
    @GetMapping("/channel-ranking")
    public Result<List<Map<String, Object>>> getChannelRanking(
            @Parameter(description = "年份") @RequestParam(defaultValue = "2026") Integer year,
            @Parameter(description = "月份") @RequestParam(required = false) Integer month) {
        return Result.success("获取成功", budgetAnalysisService.getChannelRanking(year, month));
    }

    @Operation(summary = "品类排名", description = "各品类完成率排名")
    @GetMapping("/category-ranking")
    public Result<List<Map<String, Object>>> getCategoryRanking(
            @Parameter(description = "年份") @RequestParam(defaultValue = "2026") Integer year,
            @Parameter(description = "月份") @RequestParam(required = false) Integer month) {
        return Result.success("获取成功", budgetAnalysisService.getCategoryRanking(year, month));
    }

    @Operation(summary = "实时监控", description = "今日实时销售与目标对比")
    @GetMapping("/today-snapshot")
    public Result<Map<String, Object>> getTodaySnapshot() {
        return Result.success("获取成功", budgetAnalysisService.getTodaySnapshot());
    }

    @Operation(summary = "KPI概览", description = "GMV同比环比、线下/线上合计、礼盒/生鲜占比、客单价、月度时间进度")
    @GetMapping("/kpi-overview")
    public Result<Map<String, Object>> getKpiOverview(
            @Parameter(description = "财年") @RequestParam(defaultValue = "2026") Integer year,
            @Parameter(description = "月份") @RequestParam(required = false) Integer month,
            @Parameter(description = "渠道代码") @RequestParam(required = false) String channelId,
            @Parameter(description = "品类名") @RequestParam(required = false) String categoryId) {
        return Result.success("获取成功", budgetAnalysisService.getKpiOverview(year, month, channelId, categoryId));
    }

    @Operation(summary = "平台销售数据", description = "京东/天猫/有赞/抖音/拼多多各平台月度订单量与销售额趋势")
    @GetMapping("/platform-sales")
    public Result<Map<String, Object>> getPlatformSales(
            @Parameter(description = "财年") @RequestParam(defaultValue = "2026") Integer year,
            @Parameter(description = "月份") @RequestParam(required = false) Integer month,
            @Parameter(description = "平台代码 jd/tm/yz/dy/pdd") @RequestParam(required = false) String platform) {
        return Result.success("获取成功", budgetAnalysisService.getPlatformSales(year, month, platform));
    }

    @Operation(summary = "SKU销售明细", description = "Top SKU销售额、完成率、同比环比")
    @GetMapping("/sku-detail")
    public Result<List<Map<String, Object>>> getSkuDetail(
            @Parameter(description = "财年") @RequestParam(defaultValue = "2026") Integer year,
            @Parameter(description = "月份") @RequestParam(required = false) Integer month,
            @Parameter(description = "渠道代码") @RequestParam(required = false) String channelId,
            @Parameter(description = "品类名") @RequestParam(required = false) String categoryId) {
        return Result.success("获取成功", budgetAnalysisService.getSkuDetail(year, month, channelId, categoryId));
    }
}
