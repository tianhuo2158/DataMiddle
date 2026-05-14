package com.platform.module.quality.controller;

import com.platform.common.result.Result;
import com.platform.module.quality.dto.NonconformingProductRequest;
import com.platform.module.quality.service.NonconformingProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 不合格品管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/quality/nonconforming")
@Tag(name = "不合格品管理")
public class NonconformingProductController {
    
    @Autowired
    private NonconformingProductService ncService;
    
    @PostMapping("/create")
    @Operation(summary = "创建不合格品单")
    public Result<String> createNonconforming(@RequestBody NonconformingProductRequest request) {
        try {
            String ncNo = ncService.createNonconforming(request);
            return Result.success(ncNo);
        } catch (Exception e) {
            log.error("创建不合格品单失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @PostMapping("/make-decision")
    @Operation(summary = "处理决策")
    public Result<Void> makeDecision(@RequestParam String ncNo,
                                 @RequestParam Integer handleDecision,
                                 @RequestParam String handlePerson) {
        try {
            ncService.makeDecision(ncNo, handleDecision, handlePerson);
            return Result.success();
        } catch (Exception e) {
            log.error("处理决策失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @PostMapping("/execute-handle")
    @Operation(summary = "执行处理")
    public Result<Void> executeHandle(@RequestParam String ncNo,
                                  @RequestParam String handleResult,
                                  @RequestParam(required = false) BigDecimal handleCost) {
        try {
            ncService.executeHandle(ncNo, handleResult, handleCost);
            return Result.success();
        } catch (Exception e) {
            log.error("执行处理失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @PostMapping("/audit")
    @Operation(summary = "审核不合格品单")
    public Result<Void> auditNonconforming(@RequestParam String ncNo,
                                       @RequestParam String auditPerson,
                                       @RequestParam boolean pass,
                                       @RequestParam(required = false) String reason) {
        try {
            ncService.auditNonconforming(ncNo, auditPerson, pass, reason);
            return Result.success();
        } catch (Exception e) {
            log.error("审核不合格品单失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/detail")
    @Operation(summary = "查询不合格品单详情")
    public Result<?> getDetail(@RequestParam String ncNo) {
        try {
            return Result.success(ncService.getByNcNo(ncNo));
        } catch (Exception e) {
            log.error("查询不合格品单详情失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/list")
    @Operation(summary = "查询不合格品单列表")
    public Result<?> getList(@RequestParam(required = false) Long warehouseId,
                        @RequestParam(required = false) Integer status) {
        try {
            return Result.success(ncService.getNonconformingList(warehouseId, status));
        } catch (Exception e) {
            log.error("查询不合格品单列表失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
