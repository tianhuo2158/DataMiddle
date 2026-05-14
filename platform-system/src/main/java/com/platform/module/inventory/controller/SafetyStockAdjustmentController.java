package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.entity.SafetyStockAdjustmentLog;
import com.platform.module.inventory.service.SafetyStockAdjustmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 安全库存动态调整控制器
 *
 * @author platform
 * @since 2026-02-11
 */
@Tag(name = "安全库存动态调整", description = "安全库存自动调整、手动调整、历史记录等功能")
@RestController
@RequestMapping("/inventory/safety-stock")
@RequiredArgsConstructor
public class SafetyStockAdjustmentController {

    private final SafetyStockAdjustmentService safetyStockAdjustmentService;

    /**
     * 自动调整安全库存
     */
    @PostMapping("/auto-adjust")
    @Operation(summary = "自动调整安全库存")
    public Result<List<SafetyStockAdjustmentLog>> autoAdjust() {
        List<SafetyStockAdjustmentLog> result = safetyStockAdjustmentService.autoAdjustSafetyStock();
        return Result.success("Auto adjustment completed, " + result.size() + " items adjusted", result);
    }

    /**
     * 手动调整安全库存
     */
    @PostMapping("/adjust")
    @Operation(summary = "手动调整安全库存")
    public Result<Void> manualAdjust(@RequestBody Map<String, Object> params) {
        Long productId = Long.valueOf(params.get("productId").toString());
        Long warehouseId = Long.valueOf(params.get("warehouseId").toString());
        Integer newSafetyStock = Integer.valueOf(params.get("newSafetyStock").toString());
        String adjustmentReason = params.get("adjustmentReason").toString();
        
        boolean success = safetyStockAdjustmentService.manualAdjustSafetyStock(
            productId, warehouseId, newSafetyStock, adjustmentReason
        );
        
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Manual adjustment completed successfully");
            return result;
        } else {
            return Result.fail("Failed to adjust safety stock");
        }
    }

    /**
     * 分页查询调整历史
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询调整历史")
    public Result<Page<SafetyStockAdjustmentLog>> getPage(
        @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
        @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
        @Parameter(description = "商品ID") @RequestParam(required = false) Long productId,
        @Parameter(description = "调整方式") @RequestParam(required = false) String adjustmentType
    ) {
        Map<String, Object> params = new HashMap<>();
        if (productId != null) {
            params.put("productId", productId);
        }
        if (adjustmentType != null) {
            params.put("adjustmentType", adjustmentType);
        }
        Page<SafetyStockAdjustmentLog> result = safetyStockAdjustmentService.getPage(page, size, params);
        return Result.success("Query successful", result);
    }

    /**
     * 根据商品查询调整历史
     */
    @GetMapping("/log/product/{productId}")
    @Operation(summary = "根据商品查询调整历史")
    public Result<List<SafetyStockAdjustmentLog>> getLogByProduct(
        @Parameter(description = "商品ID") @PathVariable Long productId
    ) {
        List<SafetyStockAdjustmentLog> result = safetyStockAdjustmentService.getLogByProduct(productId);
        return Result.success("Query successful", result);
    }

    /**
     * 根据ID查询详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询详情")
    public Result<SafetyStockAdjustmentLog> getById(
        @Parameter(description = "主键ID") @PathVariable Long id
    ) {
        SafetyStockAdjustmentLog result = safetyStockAdjustmentService.getById(id);
        if (result != null) {
            return Result.success("Query successful", result);
        } else {
            return Result.fail("Adjustment log not found");
        }
    }
}
