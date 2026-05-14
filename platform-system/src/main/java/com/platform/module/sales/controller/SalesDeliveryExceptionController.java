package com.platform.module.sales.controller;

import com.platform.common.result.Result;
import com.platform.module.sales.entity.SalesDeliveryException;
import com.platform.module.sales.service.SalesDeliveryExceptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售发货异常Controller
 *
 * @author Platform
 * @date 2026-02-10
 */
@Slf4j
@RestController
@RequestMapping("/sales/logistics/exception")
@Tag(name = "Phase3-Day3-物流异常管理")
public class SalesDeliveryExceptionController {

    @Resource
    private SalesDeliveryExceptionService exceptionService;

    @PostMapping("/create")
    @Operation(summary = "创建异常")
    public Result<Long> createException(@RequestBody SalesDeliveryException exception) {
        exception.setExceptionTime(LocalDateTime.now());
        exception.setHandleStatus("PENDING");
        boolean success = exceptionService.save(exception);
        if (success) {
            return Result.success("Exception created successfully", exception.getId());
        }
        return Result.fail("Failed to create exception");
    }

    @GetMapping("/list/{deliveryId}")
    @Operation(summary = "查询异常列表")
    public Result<List<SalesDeliveryException>> listByDeliveryId(@PathVariable Long deliveryId) {
        List<SalesDeliveryException> exceptions = exceptionService.listByDeliveryId(deliveryId);
        return Result.success("Query successful", exceptions);
    }

    @GetMapping("/pending")
    @Operation(summary = "查询待处理异常列表")
    public Result<List<SalesDeliveryException>> listPending() {
        List<SalesDeliveryException> exceptions = exceptionService.listPendingExceptions();
        return Result.success("Query successful", exceptions);
    }

    @PostMapping("/handle/{exceptionId}")
    @Operation(summary = "处理异常")
    public Result<Void> handleException(
            @PathVariable Long exceptionId,
            @RequestParam String handleUser,
            @RequestParam String handleResult) {
        boolean success = exceptionService.handleException(exceptionId, handleUser, handleResult);
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Exception handled successfully");
            return result;
        }
        return Result.fail("Failed to handle exception");
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "查询异常详情")
    public Result<SalesDeliveryException> getDetail(@PathVariable Long id) {
        SalesDeliveryException exception = exceptionService.getById(id);
        return Result.success("Query successful", exception);
    }
}
