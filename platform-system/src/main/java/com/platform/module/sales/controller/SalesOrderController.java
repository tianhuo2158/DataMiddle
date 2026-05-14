package com.platform.module.sales.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.sales.dto.BatchAuditDTO;
import com.platform.module.sales.dto.SalesOrderAuditDTO;
import com.platform.module.sales.dto.SalesOrderDTO;
import com.platform.module.sales.service.SalesOrderService;
import com.platform.module.sales.vo.SalesOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 销售订单Controller
 *
 * @author platform
 * @since 2026-01-04
 */
@RestController
@RequestMapping("/sales/order")
@RequiredArgsConstructor
@Tag(name = "销售订单管理", description = "销售订单的增删改查及审核流程")
public class SalesOrderController {

    private final SalesOrderService salesOrderService;

    @PostMapping
    @Operation(summary = "创建销售订单", description = "创建新的销售订单，默认为草稿状态")
    public Result<Long> create(@Validated @RequestBody SalesOrderDTO dto) {
        Long id = salesOrderService.create(dto);
        return Result.success(id);
    }

    @PutMapping
    @Operation(summary = "更新销售订单", description = "只有草稿状态的订单才能更新")
    public Result<Void> update(@Validated @RequestBody SalesOrderDTO dto) {
        salesOrderService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除销售订单", description = "逻辑删除，只有草稿状态的订单才能删除")
    public Result<Void> delete(@PathVariable Long id) {
        salesOrderService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询销售订单详情", description = "根据ID查询订单详情，包含明细信息")
    public Result<SalesOrderVO> getById(@PathVariable Long id) {
        SalesOrderVO vo = salesOrderService.getById(id);
        return Result.success(vo);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询销售订单", description = "支持按状态、单号、客户筛选")
    public Result<Page<SalesOrderVO>> page(
            @Parameter(description = "当前页", example = "1")
            @RequestParam(defaultValue = "1") Integer current,

            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer size,

            @Parameter(description = "状态: 0-草稿 1-待审核 2-已审核 3-部分出库 4-全部出库 9-已取消")
            @RequestParam(required = false) Integer status,

            @Parameter(description = "销售单号")
            @RequestParam(required = false) String orderNo,

            @Parameter(description = "客户ID")
            @RequestParam(required = false) Long customerId
    ) {
        Page<SalesOrderVO> page = salesOrderService.page(current, size, status, orderNo, customerId);
        return Result.success(page);
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "提交审核", description = "将草稿状态的订单提交审核")
    public Result<Void> submit(@PathVariable Long id) {
        salesOrderService.submit(id);
        return Result.success();
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "审核通过", description = "审核通过销售订单")
    public Result<Void> approve(@PathVariable Long id) {
        salesOrderService.approve(id);
        return Result.success();
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "审核驳回", description = "驳回销售订单，退回草稿状态")
    public Result<Void> reject(
            @PathVariable Long id,
            @Parameter(description = "驳回原因", required = true)
            @RequestParam String reason
    ) {
        salesOrderService.reject(id, reason);
        return Result.success();
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "取消订单", description = "取消销售订单，已出库的订单不能取消")
    public Result<Void> cancel(
            @PathVariable Long id,
            @Parameter(description = "取消原因", required = true)
            @RequestParam String reason
    ) {
        salesOrderService.cancel(id, reason);
        return Result.success();
    }

    @PostMapping("/{id}/push-wdt")
    @Operation(summary = "推送到旺店通", description = "将已审核的订单推送到旺店通")
    public Result<Void> pushToWdt(@PathVariable Long id) {
        salesOrderService.pushToWdt(id);
        return Result.success();
    }

    @PostMapping("/audit")
    @Operation(summary = "审核订单", description = "审核订单（通过/拒绝），支持单个订单审核")
    public Result<Void> auditOrder(@Validated @RequestBody SalesOrderAuditDTO dto) {
        salesOrderService.auditOrder(dto.getOrderId(), dto.getAuditStatus(), dto.getAuditRemark());
        return Result.success();
    }

    @PostMapping("/batch-audit")
    @Operation(summary = "批量审核订单", description = "批量审核多个订单，返回成功数量")
    public Result<Integer> batchAudit(@Validated @RequestBody BatchAuditDTO dto) {
        int successCount = salesOrderService.batchAuditOrders(
                dto.getOrderIds(), 
                dto.getAuditStatus(), 
                dto.getAuditRemark()
        );
        return Result.success(successCount);
    }
}
