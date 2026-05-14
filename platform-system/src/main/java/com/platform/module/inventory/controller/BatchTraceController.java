package com.platform.module.inventory.controller;

import com.platform.common.result.Result;
import com.platform.module.inventory.service.BatchTraceService;
import com.platform.module.inventory.vo.BatchFullTraceVO;
import com.platform.module.inventory.vo.BatchTraceVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 批次追溯控制器
 *
 * @author platform
 * @since 2026-01-09
 */
@Tag(name = "批次追溯管理", description = "批次全链路追溯、来源/去向追溯接口")
@RestController
@RequestMapping("/inventory/batch-trace")
@RequiredArgsConstructor
public class BatchTraceController {

    private final BatchTraceService batchTraceService;

    @Operation(summary = "获取批次全链路追溯")
    @GetMapping("/full/{batchNo}")
    public Result<BatchFullTraceVO> getFullTrace(
            @Parameter(description = "批次号", required = true) @PathVariable String batchNo) {
        
        BatchFullTraceVO fullTrace = batchTraceService.getFullTrace(batchNo);
        return Result.success(fullTrace);
    }

    @Operation(summary = "获取批次追溯记录")
    @GetMapping("/records/{batchNo}")
    public Result<List<BatchTraceVO>> getTraceRecords(
            @Parameter(description = "批次号", required = true) @PathVariable String batchNo) {
        
        List<BatchTraceVO> records = batchTraceService.getTraceRecords(batchNo);
        return Result.success(records);
    }

    @Operation(summary = "追溯商品来源(向上追溯)")
    @GetMapping("/source/{batchNo}")
    public Result<List<BatchTraceVO>> traceSource(
            @Parameter(description = "批次号", required = true) @PathVariable String batchNo) {
        
        List<BatchTraceVO> source = batchTraceService.traceSource(batchNo);
        return Result.success(source);
    }

    @Operation(summary = "追溯商品去向(向下追溯)")
    @GetMapping("/destination/{batchNo}")
    public Result<List<BatchTraceVO>> traceDestination(
            @Parameter(description = "批次号", required = true) @PathVariable String batchNo) {
        
        List<BatchTraceVO> destination = batchTraceService.traceDestination(batchNo);
        return Result.success(destination);
    }

    @Operation(summary = "生成追溯报告(PDF)")
    @GetMapping("/report/{batchNo}")
    public ResponseEntity<byte[]> generateTraceReport(
            @Parameter(description = "批次号", required = true) @PathVariable String batchNo) {
        
        byte[] pdfBytes = batchTraceService.generateTraceReport(batchNo);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "batch_trace_" + batchNo + ".pdf");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }

    @Operation(summary = "导出追溯记录(Excel)")
    @GetMapping("/export/{batchNo}")
    public ResponseEntity<byte[]> exportTraceToExcel(
            @Parameter(description = "批次号", required = true) @PathVariable String batchNo) {
        
        byte[] excelBytes = batchTraceService.exportTraceToExcel(batchNo);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "batch_trace_" + batchNo + ".xlsx");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(excelBytes);
    }
}
