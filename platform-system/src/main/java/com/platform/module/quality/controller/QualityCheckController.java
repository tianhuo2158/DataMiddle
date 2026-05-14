package com.platform.module.quality.controller;

import com.platform.common.result.Result;
import com.platform.module.quality.dto.CheckResultInput;
import com.platform.module.quality.dto.QualityCheckRequest;
import com.platform.module.quality.service.QualityCheckService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 质检单管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/quality/check")
@Tag(name = "质检单管理")
public class QualityCheckController {
    
    @Autowired
    private QualityCheckService checkService;
    
    @PostMapping("/create")
    @Operation(summary = "创建质检单")
    public Result<String> createCheck(@RequestBody QualityCheckRequest request) {
        try {
            String checkNo = checkService.createCheck(request);
            return Result.success(checkNo);
        } catch (Exception e) {
            log.error("创建质检单失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @PostMapping("/start")
    @Operation(summary = "开始质检")
    public Result<Void> startCheck(@RequestParam String checkNo) {
        try {
            checkService.startCheck(checkNo);
            return Result.success();
        } catch (Exception e) {
            log.error("开始质检失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @PostMapping("/input-result")
    @Operation(summary = "录入质检结果")
    public Result<Void> inputResult(@RequestBody List<CheckResultInput> inputs) {
        try {
            checkService.inputCheckResult(inputs);
            return Result.success();
        } catch (Exception e) {
            log.error("录入质检结果失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @PostMapping("/finish")
    @Operation(summary = "完成质检")
    public Result<Void> finishCheck(@RequestParam String checkNo) {
        try {
            checkService.finishCheck(checkNo);
            return Result.success();
        } catch (Exception e) {
            log.error("完成质检失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @PostMapping("/audit")
    @Operation(summary = "审核质检单")
    public Result<Void> auditCheck(@RequestParam String checkNo,
                               @RequestParam String auditPerson,
                               @RequestParam boolean pass,
                               @RequestParam(required = false) String reason) {
        try {
            checkService.auditCheck(checkNo, auditPerson, pass, reason);
            return Result.success();
        } catch (Exception e) {
            log.error("审核质检单失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @PostMapping("/cancel")
    @Operation(summary = "取消质检单")
    public Result<Void> cancelCheck(@RequestParam String checkNo,
                                @RequestParam String reason) {
        try {
            checkService.cancelCheck(checkNo, reason);
            return Result.success();
        } catch (Exception e) {
            log.error("取消质检单失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/detail")
    @Operation(summary = "查询质检单详情")
    public Result<?> getDetail(@RequestParam String checkNo) {
        try {
            return Result.success(checkService.getByCheckNo(checkNo));
        } catch (Exception e) {
            log.error("查询质检单详情失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    @GetMapping("/list")
    @Operation(summary = "查询质检单列表")
    public Result<?> getList(@RequestParam(required = false) Long warehouseId,
                        @RequestParam(required = false) Integer checkType,
                        @RequestParam(required = false) Integer status) {
        try {
            return Result.success(checkService.getCheckList(warehouseId, checkType, status));
        } catch (Exception e) {
            log.error("查询质检单列表失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
