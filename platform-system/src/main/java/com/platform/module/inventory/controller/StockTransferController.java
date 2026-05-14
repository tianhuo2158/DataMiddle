package com.platform.module.inventory.controller;

import com.platform.common.result.Result;
import com.platform.module.inventory.dto.TransferRequest;
import com.platform.module.inventory.service.StockTransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 库存调拨控制器
 */
@Slf4j
@RestController
@RequestMapping("/inventory/stock-transfer")
@Tag(name = "库存调拨管理")
public class StockTransferController {
    
    @Autowired
    private StockTransferService transferService;
    
    @PostMapping("/create")
    @Operation(summary = "创建调拨单")
    public Result<String> createTransfer(@RequestBody TransferRequest request) {
        try {
            String transferNo = transferService.createTransfer(request);
            return Result.success(transferNo);
        } catch (Exception e) {
            log.error("创建调拨单失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @PostMapping("/audit")
    @Operation(summary = "审核调拨单")
    public Result<Void> auditTransfer(@RequestParam String transferNo,
                                  @RequestParam String auditPerson,
                                  @RequestParam boolean pass,
                                  @RequestParam(required = false) String reason) {
        try {
            transferService.auditTransfer(transferNo, auditPerson, pass, reason);
            return Result.success();
        } catch (Exception e) {
            log.error("审核调拨单失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @PostMapping("/execute-out")
    @Operation(summary = "执行调出")
    public Result<Void> executeOut(@RequestParam String transferNo,
                               @RequestParam String outPerson) {
        try {
            transferService.executeOut(transferNo, outPerson);
            return Result.success();
        } catch (Exception e) {
            log.error("执行调出失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @PostMapping("/execute-in")
    @Operation(summary = "执行调入")
    public Result<Void> executeIn(@RequestParam String transferNo,
                              @RequestParam String inPerson) {
        try {
            transferService.executeIn(transferNo, inPerson);
            return Result.success();
        } catch (Exception e) {
            log.error("执行调入失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @PostMapping("/cancel")
    @Operation(summary = "取消调拨单")
    public Result<Void> cancelTransfer(@RequestParam String transferNo,
                                   @RequestParam String reason) {
        try {
            transferService.cancelTransfer(transferNo, reason);
            return Result.success();
        } catch (Exception e) {
            log.error("取消调拨单失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/detail")
    @Operation(summary = "查询调拨单详情")
    public Result<?> getDetail(@RequestParam String transferNo) {
        try {
            return Result.success(transferService.getByTransferNo(transferNo));
        } catch (Exception e) {
            log.error("查询调拨单详情失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/list")
    @Operation(summary = "查询调拨单列表")
    public Result<?> getList(@RequestParam(required = false) Long warehouseId,
                        @RequestParam(required = false) Integer status) {
        try {
            return Result.success(transferService.getTransferList(warehouseId, status));
        } catch (Exception e) {
            log.error("查询调拨单列表失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
