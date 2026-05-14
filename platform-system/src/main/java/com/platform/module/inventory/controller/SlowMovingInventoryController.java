package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.entity.SlowMovingInventory;
import com.platform.module.inventory.service.SlowMovingInventoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;

/**
 * 滞销商品Controller
 *
 * @author platform
 * @since 2026-02-13
 */
@Slf4j
@Tag(name = "滞销商品管理")
@RestController
@RequestMapping("/inventory/slow-moving")
public class SlowMovingInventoryController {

    @Resource
    private SlowMovingInventoryService slowMovingService;

    @Operation(summary = "检测滞销商品")
    @PostMapping("/detect")
    public Result<SlowMovingInventory> detectSlowMoving(@RequestBody Map<String, Object> params) {
        try {
            SlowMovingInventory result = slowMovingService.detectSlowMoving(params);
            return Result.success("Slow moving detection completed", result);
        } catch (Exception e) {
            log.error("Slow moving detection failed", e);
            return Result.fail("Detection failed: " + e.getMessage());
        }
    }

    @Operation(summary = "分页查询滞销商品")
    @GetMapping("/list")
    public Result<Page<SlowMovingInventory>> getSlowMovingList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Page<SlowMovingInventory> page = slowMovingService.getSlowMovingList(pageNum, pageSize);
            return Result.success("Query successful", page);
        } catch (Exception e) {
            log.error("Query failed", e);
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    @Operation(summary = "查询滞销商品详情")
    @GetMapping("/{id}")
    public Result<SlowMovingInventory> getById(@PathVariable Long id) {
        try {
            SlowMovingInventory slowMoving = slowMovingService.getById(id);
            if (slowMoving == null) {
                return Result.fail("Record not found");
            }
            return Result.success("Query successful", slowMoving);
        } catch (Exception e) {
            log.error("Query failed", e);
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    @Operation(summary = "按仓库查询滞销商品")
    @GetMapping("/by-warehouse/{warehouseId}")
    public Result<Page<SlowMovingInventory>> getByWarehouse(
            @PathVariable Long warehouseId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Page<SlowMovingInventory> page = slowMovingService.getByWarehouse(warehouseId, pageNum, pageSize);
            return Result.success("Query successful", page);
        } catch (Exception e) {
            log.error("Query failed", e);
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    @Operation(summary = "按风险等级查询滞销商品")
    @GetMapping("/by-risk/{riskLevel}")
    public Result<Page<SlowMovingInventory>> getByRiskLevel(
            @PathVariable String riskLevel,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Page<SlowMovingInventory> page = slowMovingService.getByRiskLevel(riskLevel, pageNum, pageSize);
            return Result.success("Query successful", page);
        } catch (Exception e) {
            log.error("Query failed", e);
            return Result.fail("Query failed: " + e.getMessage());
        }
    }

    @Operation(summary = "处理滞销商品")
    @PutMapping("/{id}/handle")
    public Result<Void> handleSlowMoving(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        try {
            slowMovingService.handleSlowMoving(id, params);
            Result<Void> result = Result.success();
            result.setMessage("Handling completed");
            return result;
        } catch (Exception e) {
            log.error("Handling failed", e);
            return Result.fail("Handling failed: " + e.getMessage());
        }
    }

    @Operation(summary = "删除滞销商品记录")
    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        try {
            slowMovingService.deleteById(id);
            Result<Void> result = Result.success();
            result.setMessage("Delete successful");
            return result;
        } catch (Exception e) {
            log.error("Delete failed", e);
            return Result.fail("Delete failed: " + e.getMessage());
        }
    }
}
