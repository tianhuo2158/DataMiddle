package com.platform.module.presale.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.presale.entity.PresaleOrder;
import com.platform.module.presale.entity.PresaleOrderStateLog;
import com.platform.module.presale.service.PresaleOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/presale/order")
@Tag(name = "预售订单状态机管理")
public class PresaleOrderController {

    @Autowired
    private PresaleOrderService presaleOrderService;

    // ─── 查询接口 ───────────────────────────────────────

    @GetMapping("/page")
    @Operation(summary = "分页查询预售订单")
    public Result<IPage<PresaleOrder>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status) {
        try {
            return Result.success("查询成功",
                    presaleOrderService.page(new Page<>(pageNum, pageSize), activityId, userId, status));
        } catch (Exception e) {
            log.error("查询预售订单失败", e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/stats/{activityId}")
    @Operation(summary = "查询活动订单统计（含退款数据）")
    public Result<Map<String, Object>> getStats(@PathVariable Long activityId) {
        try {
            return Result.success("查询成功", presaleOrderService.getOrderStats(activityId));
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}/detail")
    @Operation(summary = "查询订单详情（含状态日志 + 可用操作）")
    public Result<Map<String, Object>> getDetail(@PathVariable Long id) {
        try {
            return Result.success("查询成功", presaleOrderService.getOrderDetail(id));
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}/state-logs")
    @Operation(summary = "查询订单状态变更日志")
    public Result<List<PresaleOrderStateLog>> getStateLogs(@PathVariable Long id) {
        try {
            return Result.success("查询成功", presaleOrderService.getStateLogs(id));
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "查询用户的所有预售订单")
    public Result<List<PresaleOrder>> listByUser(@PathVariable Long userId) {
        try {
            return Result.success("查询成功", presaleOrderService.listByUser(userId));
        } catch (Exception e) {
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    @GetMapping("/my")
    @Operation(summary = "查询当前用户预售订单（分页，小程序/前端使用）")
    public Result<IPage<PresaleOrder>> myOrders(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status) {
        try {
            return Result.success("查询成功",
                    presaleOrderService.page(new Page<>(pageNum, pageSize), null, userId, status));
        } catch (Exception e) {
            log.error("查询我的预售订单失败, userId={}", userId, e);
            return Result.fail("查询失败: " + e.getMessage());
        }
    }

    // ─── 创建订单 ────────────────────────────────────────

    @PostMapping("/create")
    @Operation(summary = "创建预售订单（支付定金）")
    public Result<PresaleOrder> create(@RequestBody PresaleOrder order) {
        try {
            return Result.success("预售订单创建成功", presaleOrderService.createOrder(order));
        } catch (Exception e) {
            log.error("创建预售订单失败", e);
            return Result.fail("下单失败: " + e.getMessage());
        }
    }

    // ─── 状态机操作接口 ───────────────────────────────────

    @PostMapping("/{id}/pay-balance")
    @Operation(summary = "支付尾款 [DEPOSIT_PAID → BALANCE_PAID]")
    public Result<Void> payBalance(@PathVariable Long id) {
        try {
            presaleOrderService.payBalance(id);
            Result<Void> r = Result.success(); r.setMessage("尾款支付成功"); return r;
        } catch (Exception e) {
            log.error("支付尾款失败, orderId={}", id, e);
            return Result.fail("支付失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/ship")
    @Operation(summary = "单品发货 [BALANCE_PAID → SHIPPED]")
    public Result<Void> shipOrder(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "0") Long operatorId) {
        try {
            presaleOrderService.shipOrder(id, operatorId);
            Result<Void> r = Result.success(); r.setMessage("发货成功"); return r;
        } catch (Exception e) {
            log.error("发货失败, orderId={}", id, e);
            return Result.fail("发货失败: " + e.getMessage());
        }
    }

    @PostMapping("/batch-ship/{activityId}")
    @Operation(summary = "批量发货（活动维度）[BALANCE_PAID → SHIPPED]")
    public Result<Void> batchShip(@PathVariable Long activityId) {
        try {
            presaleOrderService.batchShip(activityId);
            Result<Void> r = Result.success(); r.setMessage("批量发货完成"); return r;
        } catch (Exception e) {
            log.error("批量发货失败, activityId={}", activityId, e);
            return Result.fail("发货失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/confirm-receipt")
    @Operation(summary = "确认收货 [SHIPPED → COMPLETED]")
    public Result<Void> confirmReceipt(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "0") Long userId) {
        try {
            presaleOrderService.confirmReceipt(id, userId);
            Result<Void> r = Result.success(); r.setMessage("收货确认成功"); return r;
        } catch (Exception e) {
            log.error("确认收货失败, orderId={}", id, e);
            return Result.fail("确认收货失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/apply-refund")
    @Operation(summary = "申请退款 [BALANCE_PAID/SHIPPED → REFUND_PENDING]")
    public Result<Void> applyRefund(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false, defaultValue = "0") Long operatorId,
            @RequestParam(required = false, defaultValue = "USER") String operatorType) {
        try {
            presaleOrderService.applyRefund(id, reason, operatorId, operatorType);
            Result<Void> r = Result.success(); r.setMessage("退款申请已提交，等待审核"); return r;
        } catch (Exception e) {
            log.error("申请退款失败, orderId={}", id, e);
            return Result.fail("申请退款失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/approve-refund")
    @Operation(summary = "审核退款通过 [REFUND_PENDING → REFUND_DONE]")
    public Result<Void> approveRefund(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "0") Long operatorId,
            @RequestParam(required = false) String remark) {
        try {
            presaleOrderService.approveRefund(id, operatorId, remark);
            Result<Void> r = Result.success(); r.setMessage("退款已审核通过"); return r;
        } catch (Exception e) {
            log.error("审核退款失败, orderId={}", id, e);
            return Result.fail("审核退款失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/reject-refund")
    @Operation(summary = "审核退款拒绝 [REFUND_PENDING → REFUND_REJECTED]")
    public Result<Void> rejectRefund(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "0") Long operatorId,
            @RequestParam(required = false) String remark) {
        try {
            presaleOrderService.rejectRefund(id, operatorId, remark);
            Result<Void> r = Result.success(); r.setMessage("退款已拒绝"); return r;
        } catch (Exception e) {
            log.error("拒绝退款失败, orderId={}", id, e);
            return Result.fail("拒绝退款失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "取消预售订单 [DEPOSIT_PAID/BALANCE_PENDING → USER_CANCELLED]")
    public Result<Void> cancel(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        try {
            presaleOrderService.cancelOrder(id, reason != null ? reason : "用户主动取消");
            Result<Void> r = Result.success(); r.setMessage("订单已取消"); return r;
        } catch (Exception e) {
            log.error("取消预售订单失败, orderId={}", id, e);
            return Result.fail("取消失败: " + e.getMessage());
        }
    }

    @PostMapping("/cancel-timeout")
    @Operation(summary = "手动触发超时取消（测试用）")
    public Result<Object> cancelTimeout() {
        try {
            int count = presaleOrderService.cancelTimeoutOrders();
            return Result.success("超时取消完成", Map.of("cancelledCount", count));
        } catch (Exception e) {
            return Result.fail("执行失败: " + e.getMessage());
        }
    }
}
