package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.entity.ObsoleteStockAnalysis;
import com.platform.module.inventory.service.ObsoleteStockAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 呆滞库存分析控制器
 *
 * @author platform
 * @since 2026-02-11
 */
@Tag(name = "呆滞库存分析", description = "呆滞库存分析、查询、处置建议等功能")
@RestController
@RequestMapping("/inventory/obsolete")
@RequiredArgsConstructor
public class ObsoleteStockAnalysisController {

    private final ObsoleteStockAnalysisService obsoleteStockAnalysisService;

    /**
     * 分析呆滞库存
     */
    @PostMapping("/analyze")
    @Operation(summary = "分析呆滞库存")
    public Result<List<ObsoleteStockAnalysis>> analyze() {
        List<ObsoleteStockAnalysis> result = obsoleteStockAnalysisService.analyzeObsoleteStock();
        return Result.success("Obsolete stock analysis completed", result);
    }

    /**
     * 分页查询呆滞库存
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询呆滞库存")
    public Result<Page<ObsoleteStockAnalysis>> getPage(
        @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
        @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
        @Parameter(description = "呆滞等级") @RequestParam(required = false) String level,
        @Parameter(description = "最小无销售天数") @RequestParam(required = false) Integer minDays
    ) {
        Map<String, Object> params = new HashMap<>();
        if (level != null) {
            params.put("level", level);
        }
        if (minDays != null) {
            params.put("minDays", minDays);
        }
        Page<ObsoleteStockAnalysis> result = obsoleteStockAnalysisService.getPage(page, size, params);
        return Result.success("Query successful", result);
    }

    /**
     * 根据呆滞等级查询
     */
    @GetMapping("/list")
    @Operation(summary = "根据呆滞等级查询")
    public Result<List<ObsoleteStockAnalysis>> getByLevel(
        @Parameter(description = "呆滞等级") @RequestParam(required = false) String level,
        @Parameter(description = "最小无销售天数") @RequestParam(required = false) Integer minDays
    ) {
        List<ObsoleteStockAnalysis> result;
        if (level != null) {
            result = obsoleteStockAnalysisService.getByLevel(level);
        } else if (minDays != null) {
            result = obsoleteStockAnalysisService.getByDays(minDays);
        } else {
            // 如果没有参数，返回空列表或抛出异常
            result = List.of();
        }
        return Result.success("Query successful", result);
    }

    /**
     * 根据ID查询详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询详情")
    public Result<ObsoleteStockAnalysis> getById(
        @Parameter(description = "主键ID") @PathVariable Long id
    ) {
        ObsoleteStockAnalysis result = obsoleteStockAnalysisService.getById(id);
        if (result != null) {
            return Result.success("Query successful", result);
        } else {
            return Result.fail("Obsolete stock analysis not found");
        }
    }

    /**
     * 更新处置建议
     */
    @PutMapping("/{id}/disposal")
    @Operation(summary = "更新处置建议")
    public Result<Void> updateDisposalSuggestion(
        @Parameter(description = "主键ID") @PathVariable Long id,
        @Parameter(description = "处置建议") @RequestParam(required = false) String disposalSuggestion,
        @RequestBody(required = false) Map<String, Object> body
    ) {
        // Support both @RequestParam (URL query) and @RequestBody (JSON)
        String suggestion = disposalSuggestion;
        if ((suggestion == null || suggestion.isEmpty()) && body != null && body.get("disposalSuggestion") != null) {
            suggestion = body.get("disposalSuggestion").toString();
        }
        if (suggestion == null || suggestion.isEmpty()) {
            return Result.fail("disposalSuggestion is required");
        }
        boolean success = obsoleteStockAnalysisService.updateDisposalSuggestion(id, suggestion);
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Disposal suggestion updated successfully");
            return result;
        } else {
            return Result.fail("Failed to update disposal suggestion");
        }
    }
}
