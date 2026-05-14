package com.platform.module.quality.controller;

import com.platform.common.result.Result;
import com.platform.module.quality.service.QualityTraceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 质量追溯控制器
 */
@Slf4j
@RestController
@RequestMapping("/quality/trace")
@Tag(name = "质量追溯")
public class QualityTraceController {
    
    @Autowired
    private QualityTraceService traceService;
    
    @GetMapping("/by-batch")
    @Operation(summary = "根据批次号查询质量追溯")
    public Result<?> getTraceByBatch(@RequestParam String batchNo) {
        try {
            return Result.success(traceService.getTraceByBatchNo(batchNo));
        } catch (Exception e) {
            log.error("查询批次质量追溯失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/by-product")
    @Operation(summary = "根据商品查询质量追溯")
    public Result<?> getTraceByProduct(@RequestParam Long productId) {
        try {
            return Result.success(traceService.getTraceByProduct(productId));
        } catch (Exception e) {
            log.error("查询商品质量追溯失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/by-doc")
    @Operation(summary = "根据单据查询质量追溯")
    public Result<?> getTraceByDoc(@RequestParam String docType,
                              @RequestParam String docNo) {
        try {
            return Result.success(traceService.getTraceByDoc(docType, docNo));
        } catch (Exception e) {
            log.error("查询单据质量追溯失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/statistics")
    @Operation(summary = "查询质量统计")
    public Result<?> getStatistics(@RequestParam(required = false) Long warehouseId,
                              @RequestParam(required = false) String startDate,
                              @RequestParam(required = false) String endDate) {
        try {
            return Result.success(traceService.getQualityStatistics(warehouseId, startDate, endDate));
        } catch (Exception e) {
            log.error("查询质量统计失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
