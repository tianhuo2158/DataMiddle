package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.dto.BatchQueryDTO;
import com.platform.module.inventory.service.BatchService;
import com.platform.module.inventory.vo.BatchInfoVO;
import com.platform.module.inventory.vo.BatchTraceVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 批次管理控制器
 *
 * @author platform
 * @since 2026-01-07
 */
@Tag(name = "批次管理", description = "批次追溯、查询、预警接口")
@RestController
@RequestMapping("/inventory/batch")
@RequiredArgsConstructor
public class BatchController {

    private final BatchService batchService;

    @Operation(summary = "分页查询批次列表")
    @GetMapping("/page")
    public Result<IPage<BatchInfoVO>> pageList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "批次号") @RequestParam(required = false) String batchNo,
            @Parameter(description = "商品ID") @RequestParam(required = false) Long productId,
            @Parameter(description = "商品编码") @RequestParam(required = false) String productCode,
            @Parameter(description = "商品名称") @RequestParam(required = false) String productName,
            @Parameter(description = "仓库ID") @RequestParam(required = false) Long warehouseId,
            @Parameter(description = "法人主体ID") @RequestParam(required = false) Long legalEntityId,
            @Parameter(description = "供应商ID") @RequestParam(required = false) Long supplierId,
            @Parameter(description = "采购订单号") @RequestParam(required = false) String purchaseOrderNo,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "是否即将过期") @RequestParam(required = false) Boolean expiringSoon,
            @Parameter(description = "是否已过期") @RequestParam(required = false) Boolean expired) {

        BatchQueryDTO query = new BatchQueryDTO();
        query.setBatchNo(batchNo);
        query.setProductId(productId);
        query.setProductCode(productCode);
        query.setProductName(productName);
        query.setWarehouseId(warehouseId);
        query.setLegalEntityId(legalEntityId);
        query.setSupplierId(supplierId);
        query.setPurchaseOrderNo(purchaseOrderNo);
        query.setStatus(status);
        query.setExpiringSoon(expiringSoon);
        query.setExpired(expired);

        Page<BatchInfoVO> page = new Page<>(current, size);
        IPage<BatchInfoVO> result = batchService.pageList(page, query);
        return Result.success(result);
    }

    @Operation(summary = "查询批次详情")
    @GetMapping("/{batchNo}")
    public Result<BatchInfoVO> getDetail(
            @Parameter(description = "批次号", required = true) @PathVariable String batchNo) {
        
        BatchInfoVO batchInfo = batchService.getByBatchNo(batchNo);
        return Result.success(batchInfo);
    }

    @Operation(summary = "查询批次追溯记录")
    @GetMapping("/{batchNo}/trace")
    public Result<List<BatchTraceVO>> getTrace(
            @Parameter(description = "批次号", required = true) @PathVariable String batchNo) {
        
        List<BatchTraceVO> traceList = batchService.getTraceByBatchNo(batchNo);
        return Result.success(traceList);
    }

    @Operation(summary = "查询即将过期批次")
    @GetMapping("/expiring")
    public Result<List<BatchInfoVO>> getExpiringBatches(
            @Parameter(description = "天数,默认7天") @RequestParam(required = false, defaultValue = "7") Integer days) {
        
        List<BatchInfoVO> batches = batchService.getExpiringBatches(days);
        return Result.success(batches);
    }

    @Operation(summary = "生成批次号")
    @GetMapping("/generate")
    public Result<String> generateBatchNo() {
        String batchNo = batchService.generateBatchNo();
        return Result.success(batchNo);
    }
}
