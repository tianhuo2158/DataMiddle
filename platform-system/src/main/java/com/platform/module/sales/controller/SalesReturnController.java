package com.platform.module.sales.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.sales.dto.SalesReturnDTO;
import com.platform.module.sales.service.SalesReturnService;
import com.platform.module.sales.vo.SalesReturnVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 销售退货控制器
 *
 * @author system
 * @since 2026-01-17
 */
@RestController
@RequestMapping("/sales/return")
@Tag(name = "销售退货管理", description = "销售退货相关接口")
@RequiredArgsConstructor
public class SalesReturnController {

    private final SalesReturnService salesReturnService;

    @PostMapping
    @Operation(summary = "创建退货单", description = "根据销售订单创建退货单")
    public Result<Long> create(@RequestBody SalesReturnDTO dto) {
        Long id = salesReturnService.create(dto);
        return Result.success(id);
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "审核退货单", description = "审核通过退货单")
    public Result<Void> approve(
            @Parameter(description = "退货单ID") @PathVariable Long id,
            @Parameter(description = "审核人") @RequestParam(required = false) String approver,
            @Parameter(description = "审核意见") @RequestParam(required = false) String approveRemark) {
        salesReturnService.approve(id, approver != null ? approver : "system", approveRemark);
        return Result.success();
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "驳回退货单", description = "驳回退货申请")
    public Result<Void> reject(
            @Parameter(description = "退货单ID") @PathVariable Long id,
            @Parameter(description = "驳回原因") @RequestParam String rejectReason) {
        salesReturnService.reject(id, rejectReason);
        return Result.success();
    }

    @PostMapping("/{id}/inbound")
    @Operation(summary = "退货入库", description = "处理退货商品入库")
    public Result<Void> processInbound(@Parameter(description = "退货单ID") @PathVariable Long id) {
        salesReturnService.processInbound(id);
        return Result.success();
    }

    @PostMapping("/{id}/refund")
    @Operation(summary = "退款处理", description = "处理退款操作")
    public Result<Void> processRefund(
            @Parameter(description = "退货单ID") @PathVariable Long id,
            @Parameter(description = "退款金额") @RequestParam BigDecimal refundAmount) {
        salesReturnService.processRefund(id, refundAmount);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "取消退货单", description = "取消待审核或已审核的退货单")
    public Result<Void> cancel(@Parameter(description = "退货单ID") @PathVariable Long id) {
        salesReturnService.cancel(id);
        return Result.success();
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询退货单", description = "分页查询退货单列表")
    public Result<Page<SalesReturnVO>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "退货单号") @RequestParam(required = false) String returnNo,
            @Parameter(description = "订单号") @RequestParam(required = false) String orderNo,
            @Parameter(description = "客户ID") @RequestParam(required = false) Long customerId,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<SalesReturnVO> page = salesReturnService.page(
            new Page<>(current, size), returnNo, orderNo, customerId, status);
        return Result.success(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询退货单详情", description = "根据ID查询退货单详情")
    public Result<SalesReturnVO> getById(@Parameter(description = "退货单ID") @PathVariable Long id) {
        SalesReturnVO vo = salesReturnService.getById(id);
        return Result.success(vo);
    }

    @PostMapping("/{id}/quality-check")
    @Operation(summary = "质检完成", description = "标记退货质检完成")
    public Result<Void> qualityCheckComplete(
            @Parameter(description = "退货单ID") @PathVariable Long id,
            @Parameter(description = "质检结果: 1-合格 2-不合格") @RequestParam Integer qualityCheckResult,
            @Parameter(description = "质检人") @RequestParam(required = false) String qualityCheckBy) {
        salesReturnService.qualityCheckComplete(id, qualityCheckResult, 
            qualityCheckBy != null ? qualityCheckBy : "system");
        return Result.success();
    }
}
