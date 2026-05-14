package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.dto.BatchStockQueryDTO;
import com.platform.module.inventory.service.BatchStockService;
import com.platform.module.inventory.vo.BatchStockVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 批次库存控制器
 *
 * @author platform
 * @since 2026-01-09
 */
@Tag(name = "批次库存管理", description = "批次库存查询、预警、分析接口")
@RestController
@RequestMapping("/inventory/batch-stock")
@RequiredArgsConstructor
public class BatchStockController {

    private final BatchStockService batchStockService;

    @Operation(summary = "分页查询批次库存")
    @GetMapping("/page")
    public Result<IPage<BatchStockVO>> pageList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            BatchStockQueryDTO query) {

        Page<BatchStockVO> page = new Page<>(current, size);
        IPage<BatchStockVO> result = batchStockService.pageList(page, query);
        return Result.success(result);
    }

    @Operation(summary = "查询批次库存详情")
    @GetMapping("/{batchNo}")
    public Result<BatchStockVO> getDetail(
            @Parameter(description = "批次号", required = true) @PathVariable String batchNo) {
        
        BatchStockVO batchStock = batchStockService.getByBatchNo(batchNo);
        return Result.success(batchStock);
    }

    @Operation(summary = "查询商品的所有批次库存(FIFO排序)")
    @GetMapping("/by-product")
    public Result<List<BatchStockVO>> listByProduct(
            @Parameter(description = "商品ID", required = true) @RequestParam Long productId,
            @Parameter(description = "仓库ID", required = true) @RequestParam Long warehouseId,
            @Parameter(description = "法人主体ID", required = true) @RequestParam Long legalEntityId) {
        
        List<BatchStockVO> list = batchStockService.listByProduct(productId, warehouseId, legalEntityId);
        return Result.success(list);
    }

    @Operation(summary = "查询即将过期批次")
    @GetMapping("/expiring")
    public Result<List<BatchStockVO>> getExpiringBatches(
            @Parameter(description = "仓库ID") @RequestParam(required = false) Long warehouseId,
            @Parameter(description = "法人主体ID") @RequestParam(required = false) Long legalEntityId,
            @Parameter(description = "天数(默认7天)") @RequestParam(required = false, defaultValue = "7") Integer days) {
        
        List<BatchStockVO> list = batchStockService.getExpiringBatches(warehouseId, legalEntityId, days);
        return Result.success(list);
    }

    @Operation(summary = "查询已过期批次")
    @GetMapping("/expired")
    public Result<List<BatchStockVO>> getExpiredBatches(
            @Parameter(description = "仓库ID") @RequestParam(required = false) Long warehouseId,
            @Parameter(description = "法人主体ID") @RequestParam(required = false) Long legalEntityId) {
        
        List<BatchStockVO> list = batchStockService.getExpiredBatches(warehouseId, legalEntityId);
        return Result.success(list);
    }

    @Operation(summary = "查询库龄超标批次")
    @GetMapping("/aging")
    public Result<List<BatchStockVO>> getAgingBatches(
            @Parameter(description = "仓库ID") @RequestParam(required = false) Long warehouseId,
            @Parameter(description = "法人主体ID") @RequestParam(required = false) Long legalEntityId,
            @Parameter(description = "库龄天数阈值(默认60天)") @RequestParam(required = false, defaultValue = "60") Integer days) {
        
        List<BatchStockVO> list = batchStockService.getAgingBatches(warehouseId, legalEntityId, days);
        return Result.success(list);
    }

    @Operation(summary = "查询批次库存统计")
    @GetMapping("/summary")
    public Result<BatchStockService.BatchStockSummary> getSummary(BatchStockQueryDTO query) {
        BatchStockService.BatchStockSummary summary = batchStockService.getSummary(query);
        return Result.success(summary);
    }
}
