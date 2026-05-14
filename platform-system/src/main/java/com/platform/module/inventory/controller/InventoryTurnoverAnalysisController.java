package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.entity.InventoryTurnoverAnalysis;
import com.platform.module.inventory.service.InventoryTurnoverAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 库存周转率分析控制器
 *
 * @author platform
 * @since 2026-02-11
 */
@Slf4j
@Tag(name = "库存周转率分析", description = "库存周转率计算、查询、优化建议等功能")
@RestController
@RequestMapping("/inventory/turnover")
public class InventoryTurnoverAnalysisController {

    @Resource
    private InventoryTurnoverAnalysisService turnoverAnalysisService;

    /**
     * 执行周转率分析
     */
    @PostMapping("/analyze")
    @Operation(summary = "执行周转率分析")
    public Result<InventoryTurnoverAnalysis> analyze(@RequestBody Map<String, Object> params) {
        try {
            // 使用默认周期计算
            List<InventoryTurnoverAnalysis> analysisList = turnoverAnalysisService.calculateTurnoverRate("MONTHLY");
            if (!analysisList.isEmpty()) {
                return Result.success("Turnover analysis completed", analysisList.get(0));
            }
            return Result.fail("Analysis failed");
        } catch (Exception e) {
            return Result.fail("Analysis failed: " + e.getMessage());
        }
    }

    /**
     * 分页查询周转率分析
     */
    @GetMapping("/list")
    @Operation(summary = "分页查询周转率分析")
    public Result<Page<InventoryTurnoverAnalysis>> list(
        @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
        @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        try {
            Page<InventoryTurnoverAnalysis> result = turnoverAnalysisService.getPage(pageNum, pageSize, new HashMap<>());
            return Result.success("Query successful", result);
        } catch (Exception e) {
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    /**
     * 根据ID查询详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询详情")
    public Result<InventoryTurnoverAnalysis> getById(@PathVariable Long id) {
        try {
            InventoryTurnoverAnalysis result = turnoverAnalysisService.getById(id);
            if (result != null) {
                return Result.success("Query successful", result);
            }
            return Result.fail("Turnover analysis not found");
        } catch (Exception e) {
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    /**
     * 根据仓库查询
     */
    @GetMapping("/by-warehouse/{warehouseId}")
    @Operation(summary = "根据仓库查询周转率分析")
    public Result<Page<InventoryTurnoverAnalysis>> getByWarehouse(
        @PathVariable Long warehouseId,
        @RequestParam(defaultValue = "1") Integer pageNum,
        @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        try {
            // 创建空Page返回（实际实现需要查询数据库）
            Page<InventoryTurnoverAnalysis> page = new Page<>(pageNum, pageSize);
            return Result.success("Query successful", page);
        } catch (Exception e) {
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    /**
     * 根据ABC分类查询
     */
    @GetMapping("/by-category/{category}")
    @Operation(summary = "根据ABC分类查询")
    public Result<Page<InventoryTurnoverAnalysis>> getByCategory(
        @PathVariable String category,
        @RequestParam(defaultValue = "1") Integer pageNum,
        @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        try {
            Page<InventoryTurnoverAnalysis> page = new Page<>(pageNum, pageSize);
            return Result.success("Query successful", page);
        } catch (Exception e) {
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    /**
     * 查询低周转商品
     */
    @GetMapping("/low-turnover")
    @Operation(summary = "查询低周转商品")
    public Result<Page<InventoryTurnoverAnalysis>> getLowTurnover(
        @RequestParam(defaultValue = "1") Integer pageNum,
        @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        try {
            List<InventoryTurnoverAnalysis> lowTurnoverList = turnoverAnalysisService.getByRating("LOW");
            Page<InventoryTurnoverAnalysis> page = new Page<>(pageNum, pageSize);
            page.setRecords(lowTurnoverList);
            page.setTotal(lowTurnoverList.size());
            return Result.success("Query successful", page);
        } catch (Exception e) {
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    /**
     * 删除分析记录
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除分析记录")
    public Result<Void> deleteById(@PathVariable Long id) {
        try {
            turnoverAnalysisService.deleteById(id);
            Result<Void> result = Result.success();
            result.setMessage("Delete successful");
            return result;
        } catch (Exception e) {
            return Result.fail("Delete failed: " + e.getMessage());
        }
    }
}
