package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.dto.RefundApplyRequest;
import com.platform.module.mall.dto.RefundAuditRequest;
import com.platform.module.mall.service.MallRefundService;
import com.platform.module.mall.vo.RefundVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 退款控制器
 *
 * @author platform
 * @since 2026-02-08
 */
@Slf4j
@RestController
@RequestMapping("/mall/refund")
@Tag(name = "退款管理", description = "退款相关接口")
public class MallRefundController {

    @Autowired
    private MallRefundService refundService;

    @PostMapping("/apply")
    @Operation(summary = "申请退款")
    public Result<Long> applyRefund(@Valid @RequestBody RefundApplyRequest request,
                                     @RequestParam @Parameter(description = "用户ID") Long userId) {
        Long refundId = refundService.applyRefund(request, userId);
        return Result.success("申请成功", refundId);
    }

    @PostMapping("/audit")
    @Operation(summary = "审核退款")
    public Result<Void> auditRefund(@Valid @RequestBody RefundAuditRequest request) {
        refundService.auditRefund(request);
        Result<Void> result = Result.success();
        result.setMessage("审核成功");
        return result;
    }

    @PostMapping("/process/{refundId}")
    @Operation(summary = "处理退款")
    public Result<Void> processRefund(@PathVariable @Parameter(description = "退款ID") Long refundId) {
        refundService.processRefund(refundId);
        Result<Void> result = Result.success();
        result.setMessage("处理成功");
        return result;
    }

    @GetMapping("/detail/{refundId}")
    @Operation(summary = "查询退款详情")
    public Result<RefundVO> getRefundDetail(@PathVariable @Parameter(description = "退款ID") Long refundId,
                                             @RequestParam @Parameter(description = "用户ID") Long userId) {
        RefundVO refund = refundService.getRefundDetail(refundId, userId);
        return Result.success("查询成功", refund);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询退款列表")
    public Result<IPage<RefundVO>> getRefundPage(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页") Long current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页大小") Long size,
            @RequestParam(required = false) @Parameter(description = "退款类型") Integer refundType,
            @RequestParam(required = false) @Parameter(description = "退款状态") Integer refundStatus,
            @RequestParam @Parameter(description = "用户ID") Long userId) {
        Page<RefundVO> page = new Page<>(current, size);
        IPage<RefundVO> result = refundService.getRefundPage(page, refundType, refundStatus, userId);
        return Result.success("查询成功", result);
    }

    @PutMapping("/cancel/{refundId}")
    @Operation(summary = "取消退款申请")
    public Result<Void> cancelRefund(@PathVariable @Parameter(description = "退款ID") Long refundId,
                                      @RequestParam @Parameter(description = "用户ID") Long userId) {
        refundService.cancelRefund(refundId, userId);
        Result<Void> result = Result.success();
        result.setMessage("取消成功");
        return result;
    }
}
