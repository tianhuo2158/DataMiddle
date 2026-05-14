package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.entity.ReplenishSuggestion;
import com.platform.module.inventory.service.ReplenishSuggestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 补货建议管理Controller
 */
@Tag(name = "补货建议管理")
@RestController
@RequestMapping("/inventory/replenish")
@RequiredArgsConstructor
public class ReplenishSuggestionController {
    
    private final ReplenishSuggestionService suggestionService;
    
    @Operation(summary = "生成补货建议")
    @PostMapping("/generate")
    public Result<Integer> generate(@RequestBody Map<String, Object> params) {
        Integer count = suggestionService.generateSuggestions(params);
        return Result.success("生成补货建议成功", count);
    }
    
    @Operation(summary = "分页查询补货建议列表")
    @GetMapping("/page")
    public Result<Page<ReplenishSuggestion>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long legalEntityId,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String urgencyLevel,
            @RequestParam(required = false) String productName) {
        
        Map<String, Object> params = new java.util.HashMap<>();
        if (legalEntityId != null) params.put("legalEntityId", legalEntityId);
        if (warehouseId != null) params.put("warehouseId", warehouseId);
        if (status != null) params.put("status", status);
        if (urgencyLevel != null) params.put("urgencyLevel", urgencyLevel);
        if (productName != null) params.put("productName", productName);
        
        Page<ReplenishSuggestion> result = suggestionService.getSuggestionPage(page, size, params);
        return Result.success("操作成功", result);
    }
    
    @Operation(summary = "查询补货建议详情")
    @GetMapping("/{id}")
    public Result<ReplenishSuggestion> detail(@PathVariable Long id) {
        ReplenishSuggestion result = suggestionService.getSuggestionById(id);
        return Result.success("操作成功", result);
    }
    
    @Operation(summary = "采纳补货建议")
    @PostMapping("/{id}/adopt")
    public Result<Boolean> adopt(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Boolean result = suggestionService.adoptSuggestion(id, params);
        return Result.success("采纳建议成功", result);
    }
    
    @Operation(summary = "忽略补货建议")
    @PostMapping("/{id}/ignore")
    public Result<Boolean> ignore(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Boolean result = suggestionService.ignoreSuggestion(id, params);
        return Result.success("忽略建议成功", result);
    }
    
    @Operation(summary = "批量采纳补货建议")
    @PostMapping("/batch-adopt")
    public Result<Integer> batchAdopt(@RequestBody Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        List<Long> ids = (List<Long>) params.get("ids");
        Integer count = suggestionService.batchAdoptSuggestions(ids, params);
        return Result.success("批量采纳成功", count);
    }
    
    @Operation(summary = "删除补货建议")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        Boolean result = suggestionService.deleteSuggestion(id);
        return Result.success("删除成功", result);
    }
    
    @Operation(summary = "获取补货统计信息")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics(
            @RequestParam(required = false) Long legalEntityId,
            @RequestParam(required = false) Long warehouseId) {
        
        Map<String, Object> params = new java.util.HashMap<>();
        if (legalEntityId != null) params.put("legalEntityId", legalEntityId);
        if (warehouseId != null) params.put("warehouseId", warehouseId);
        
        Map<String, Object> result = suggestionService.getSuggestionStatistics(params);
        return Result.success("操作成功", result);
    }
}
