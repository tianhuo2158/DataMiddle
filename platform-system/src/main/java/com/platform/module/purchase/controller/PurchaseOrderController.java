package com.platform.module.purchase.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.purchase.dto.PurchaseOrderApprovalDTO;
import com.platform.module.purchase.dto.PurchaseOrderCreateDTO;
import com.platform.module.purchase.entity.PurchaseOrder;
import com.platform.module.purchase.entity.PurchaseOrderItem;
import com.platform.module.purchase.entity.PurchaseOrderApproval;
import com.platform.module.purchase.service.PurchaseOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 采购订单Controller
 *
 * @author Platform
 * @date 2026-02-05
 */
@Slf4j
@Tag(name = "采购订单管理", description = "采购订单创建、审批、查询等功能")
@RestController
@RequestMapping("/purchase/order")
@RequiredArgsConstructor
@Validated
public class PurchaseOrderController {

    private final PurchaseOrderService orderService;

    @Operation(summary = "创建采购订单")
    @PostMapping("/create")
    public Result<Long> createOrder(@RequestBody @Validated PurchaseOrderCreateDTO createDTO) {
        try {
            Long orderId = orderService.createOrder(createDTO);
            return Result.success(orderId);
        } catch (Exception e) {
            log.error("创建采购订单失败", e);
            return Result.error(500, "创建失败: " + e.getMessage());
        }
    }

    @Operation(summary = "分页查询采购订单")
    @GetMapping("/list")
    public Result<Page<PurchaseOrder>> queryOrders(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") int pageSize,
            @Parameter(description = "订单状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "订单编号") @RequestParam(required = false) String orderNo,
            @Parameter(description = "供应商ID") @RequestParam(required = false) Long supplierId) {
        try {
            Page<PurchaseOrder> result = orderService.queryOrders(page, pageSize, status, orderNo, supplierId);
            return Result.success(result);
        } catch (Exception e) {
            log.error("查询采购订单列表失败", e);
            return Result.error(500, "查询失败: " + e.getMessage());
        }
    }

    @Operation(summary = "查询采购订单详情")
    @GetMapping("/detail/{id}")
    public Result<PurchaseOrder> getOrderDetail(
            @Parameter(description = "订单ID") @PathVariable Long id) {
        try {
            PurchaseOrder order = orderService.getOrderDetail(id);
            if (order == null) {
                return Result.error(404, "订单不存在");
            }
            return Result.success(order);
        } catch (Exception e) {
            log.error("查询采购订单详情失败，ID: {}", id, e);
            return Result.error(500, "查询失败: " + e.getMessage());
        }
    }

    @Operation(summary = "查询订单明细列表")
    @GetMapping("/items/{orderId}")
    public Result<List<PurchaseOrderItem>> getOrderItems(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        try {
            List<PurchaseOrderItem> items = orderService.getOrderItems(orderId);
            return Result.success(items);
        } catch (Exception e) {
            log.error("查询订单明细失败，订单ID: {}", orderId, e);
            return Result.error(500, "查询失败: " + e.getMessage());
        }
    }

    @Operation(summary = "查询订单审批记录")
    @GetMapping("/approvals/{orderId}")
    public Result<List<PurchaseOrderApproval>> getOrderApprovals(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {
        try {
            List<PurchaseOrderApproval> approvals = orderService.getOrderApprovals(orderId);
            return Result.success(approvals);
        } catch (Exception e) {
            log.error("查询订单审批记录失败，订单ID: {}", orderId, e);
            return Result.error(500, "查询失败: " + e.getMessage());
        }
    }

    @Operation(summary = "提交采购订单审批")
    @PostMapping("/submit")
    public Result<Boolean> submitForApproval(
            @Parameter(description = "订单ID") @RequestParam Long orderId) {
        try {
            boolean success = orderService.submitForApproval(orderId);
            return Result.success(success);
        } catch (Exception e) {
            log.error("提交采购订单审批失败，订单ID: {}", orderId, e);
            return Result.error(500, "提交失败: " + e.getMessage());
        }
    }

    @Operation(summary = "审批采购订单（通过）")
    @PostMapping("/approve")
    public Result<Boolean> approveOrder(@RequestBody @Validated PurchaseOrderApprovalDTO approvalDTO) {
        try {
            boolean success = orderService.approveOrder(approvalDTO);
            return Result.success(success);
        } catch (Exception e) {
            log.error("审批采购订单失败", e);
            return Result.error(500, "审批失败: " + e.getMessage());
        }
    }

    @Operation(summary = "拒绝采购订单")
    @PostMapping("/reject")
    public Result<Boolean> rejectOrder(@RequestBody @Validated PurchaseOrderApprovalDTO approvalDTO) {
        try {
            boolean success = orderService.rejectOrder(approvalDTO);
            return Result.success(success);
        } catch (Exception e) {
            log.error("拒绝采购订单失败", e);
            return Result.error(500, "拒绝失败: " + e.getMessage());
        }
    }

    @Operation(summary = "取消采购订单")
    @PostMapping("/cancel")
    public Result<Boolean> cancelOrder(
            @Parameter(description = "订单ID") @RequestParam Long orderId,
            @Parameter(description = "取消原因") @RequestParam(required = false) String reason) {
        try {
            boolean success = orderService.cancelOrder(orderId, reason);
            return Result.success(success);
        } catch (Exception e) {
            log.error("取消采购订单失败，订单ID: {}", orderId, e);
            return Result.error(500, "取消失败: " + e.getMessage());
        }
    }

    @Operation(summary = "按状态统计订单数量")
    @GetMapping("/count-by-status")
    public Result<List<Object>> countByStatus(
            @Parameter(description = "法人主体ID") @RequestParam(required = false) Long legalEntityId) {
        try {
            List<Object> stats = orderService.countOrdersByStatus(legalEntityId);
            return Result.success(stats);
        } catch (Exception e) {
            log.error("统计订单数量失败", e);
            return Result.error(500, "统计失败: " + e.getMessage());
        }
    }
}
