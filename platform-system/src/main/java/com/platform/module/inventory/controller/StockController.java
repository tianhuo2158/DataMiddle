package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.dto.StockAdjustDTO;
import com.platform.module.inventory.dto.StockQueryDTO;
import com.platform.module.inventory.service.InventoryService;
import com.platform.module.inventory.vo.StockAdjustmentVO;
import com.platform.module.inventory.vo.StockStatisticsVO;
import com.platform.module.inventory.vo.StockVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 库存查询控制器
 *
 * @author platform
 * @since 2026-01-04
 */
@Tag(name = "库存查询管理", description = "库存查询、统计、预警、调整接口")
@RestController
@RequestMapping("/inventory/stock")
@RequiredArgsConstructor
public class StockController {

    private final InventoryService inventoryService;

    @Operation(summary = "分页查询库存列表")
    @GetMapping("/page")
    public Result<IPage<StockVO>> pageList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "仓库ID") @RequestParam(required = false) Long warehouseId,
            @Parameter(description = "商品ID") @RequestParam(required = false) Long productId,
            @Parameter(description = "商品编码") @RequestParam(required = false) String productCode,
            @Parameter(description = "商品名称") @RequestParam(required = false) String productName,
            @Parameter(description = "法人主体ID") @RequestParam(required = false) Long legalEntityId,
            @Parameter(description = "商品类型") @RequestParam(required = false) Integer productType,
            @Parameter(description = "预警类型: 1-低于最小库存 2-超过最大库存") @RequestParam(required = false) Integer alertType) {

        StockQueryDTO query = new StockQueryDTO();
        query.setWarehouseId(warehouseId);
        query.setProductId(productId);
        query.setProductCode(productCode);
        query.setProductName(productName);
        query.setLegalEntityId(legalEntityId);
        query.setProductType(productType);
        query.setAlertType(alertType);

        Page<StockVO> page = new Page<>(current, size);
        IPage<StockVO> result = inventoryService.pageList(page, query);
        return Result.success(result);
    }

    @Operation(summary = "查询库存统计")
    @GetMapping("/statistics")
    public Result<StockStatisticsVO> getStatistics(
            @Parameter(description = "仓库ID") @RequestParam(required = false) Long warehouseId,
            @Parameter(description = "法人主体ID") @RequestParam(required = false) Long legalEntityId,
            @Parameter(description = "商品类型") @RequestParam(required = false) Integer productType) {

        StockQueryDTO query = new StockQueryDTO();
        query.setWarehouseId(warehouseId);
        query.setLegalEntityId(legalEntityId);
        query.setProductType(productType);

        StockStatisticsVO statistics = inventoryService.getStatistics(query);
        return Result.success(statistics);
    }

    @Operation(summary = "查询预警库存列表")
    @GetMapping("/alert")
    public Result<List<StockVO>> getAlertStocks(
            @Parameter(description = "仓库ID") @RequestParam(required = false) Long warehouseId,
            @Parameter(description = "法人主体ID") @RequestParam(required = false) Long legalEntityId,
            @Parameter(description = "商品类型") @RequestParam(required = false) Integer productType,
            @Parameter(description = "预警类型: 1-低于最小库存 2-超过最大库存") @RequestParam(required = false) Integer alertType) {

        StockQueryDTO query = new StockQueryDTO();
        query.setWarehouseId(warehouseId);
        query.setLegalEntityId(legalEntityId);
        query.setProductType(productType);
        query.setAlertType(alertType);

        List<StockVO> alertStocks = inventoryService.getAlertStocks(query);
        return Result.success(alertStocks);
    }

    @Operation(summary = "查询单个商品库存")
    @GetMapping("/query")
    public Result<Integer> queryStock(
            @Parameter(description = "仓库ID", required = true) @RequestParam Long warehouseId,
            @Parameter(description = "商品ID", required = true) @RequestParam Long productId,
            @Parameter(description = "法人主体ID", required = true) @RequestParam Long legalEntityId) {

        Integer stock = inventoryService.queryStock(warehouseId, productId, legalEntityId);
        return Result.success(stock);
    }

    @Operation(summary = "库存调整", description = "手工增加或减少库存，支持盘盈、盘亏、损耗报废等场景")
    @PostMapping("/adjust")
    public Result<Integer> adjustStock(@RequestBody StockAdjustDTO dto) {
        Integer afterQuantity = inventoryService.adjustStock(dto);
        return Result.success(afterQuantity);
    }

    @Operation(summary = "分页查询库存调整记录")
    @GetMapping("/adjust/records")
    public Result<IPage<StockAdjustmentVO>> pageAdjustmentRecords(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "仓库ID") @RequestParam(required = false) Long warehouseId,
            @Parameter(description = "商品ID") @RequestParam(required = false) Long productId,
            @Parameter(description = "调整类型：IN-增加 OUT-减少") @RequestParam(required = false) String adjustmentType,
            @Parameter(description = "调整原因代码") @RequestParam(required = false) Integer reasonCode) {

        Page<StockAdjustmentVO> page = new Page<>(current, size);
        IPage<StockAdjustmentVO> result = inventoryService.pageAdjustmentRecords(
            page, warehouseId, productId, adjustmentType, reasonCode);
        return Result.success(result);
    }
}
