package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.entity.InventoryOptimizationSuggestion;
import com.platform.module.inventory.service.InventoryOptimizationSuggestionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 库存优化建议Controller
 *
 * @author platform
 * @since 2026-02-13
 */
@Slf4j
@Tag(name = "库存优化建议管理")
@RestController
@RequestMapping("/inventory/optimization")
public class InventoryOptimizationController {

    @Resource
    private InventoryOptimizationSuggestionService suggestionService;

    @Operation(summary = "生成优化建议")
    @PostMapping("/generate")
    public Result<InventoryOptimizationSuggestion> generateSuggestion(@RequestBody Map<String, Object> params) {
        try {
            InventoryOptimizationSuggestion result = suggestionService.generateSuggestion(params);
            return Result.success("Suggestion generated successfully", result);
        } catch (Exception e) {
            log.error("Generate suggestion failed", e);
            return Result.fail("Generate failed: " + e.getMessage());
        }
    }

    @Operation(summary = "分页查询优化建议")
    @GetMapping("/list")
    public Result<Page<InventoryOptimizationSuggestion>> getSuggestionList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Page<InventoryOptimizationSuggestion> page = suggestionService.getSuggestionList(pageNum, pageSize);
            return Result.success("Query successful", page);
        } catch (Exception e) {
            log.error("Query failed", e);
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    @Operation(summary = "查询优化建议详情")
    @GetMapping("/{id}")
    public Result<InventoryOptimizationSuggestion> getById(@PathVariable Long id) {
        try {
            InventoryOptimizationSuggestion suggestion = suggestionService.getById(id);
            if (suggestion == null) {
                return Result.fail("Suggestion not found");
            }
            return Result.success("Query successful", suggestion);
        } catch (Exception e) {
            log.error("Query failed", e);
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    @Operation(summary = "按类型查询优化建议")
    @GetMapping("/by-type/{type}")
    public Result<Page<InventoryOptimizationSuggestion>> getByType(
            @PathVariable String type,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Page<InventoryOptimizationSuggestion> page = suggestionService.getByType(type, pageNum, pageSize);
            return Result.success("Query successful", page);
        } catch (Exception e) {
            log.error("Query failed", e);
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    @Operation(summary = "按仓库查询优化建议")
    @GetMapping("/by-warehouse/{warehouseId}")
    public Result<Page<InventoryOptimizationSuggestion>> getByWarehouse(
            @PathVariable Long warehouseId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Page<InventoryOptimizationSuggestion> page = suggestionService.getByWarehouse(warehouseId, pageNum, pageSize);
            return Result.success("Query successful", page);
        } catch (Exception e) {
            log.error("Query failed", e);
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    @Operation(summary = "实施优化建议")
    @PutMapping("/{id}/implement")
    public Result<Void> implementSuggestion(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            suggestionService.implementSuggestion(id, params);
            Result<Void> result = Result.success();
            result.setMessage("Implementation completed");
            return result;
        } catch (Exception e) {
            log.error("Implementation failed", e);
            return Result.fail("Implementation failed: " + e.getMessage());
        }
    }

    @Operation(summary = "删除优化建议")
    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        try {
            suggestionService.deleteById(id);
            Result<Void> result = Result.success();
            result.setMessage("Delete successful");
            return result;
        } catch (Exception e) {
            log.error("Delete failed", e);
            return Result.fail("Delete failed: " + e.getMessage());
        }
    }
}
