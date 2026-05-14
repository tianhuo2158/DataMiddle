package com.platform.module.presale.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.presale.entity.PresaleActivity;
import com.platform.module.presale.entity.PresaleOrder;
import com.platform.module.presale.entity.PresaleOrderStateLog;
import com.platform.module.presale.entity.VirtualWarehouseQuota;
import com.platform.module.presale.mapper.PresaleActivityMapper;
import com.platform.module.presale.mapper.PresaleOrderMapper;
import com.platform.module.presale.mapper.PresaleOrderStateLogMapper;
import com.platform.module.presale.mapper.VirtualWarehouseQuotaMapper;
import com.platform.module.presale.service.PresaleOrderService;
import com.platform.module.presale.service.PresaleOrderStateMachine;
import com.platform.module.presale.service.VirtualQuotaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service("presaleOrderServiceImpl")
public class PresaleOrderServiceImpl implements PresaleOrderService {

    @Autowired
    private PresaleOrderMapper orderMapper;
    @Autowired
    private PresaleActivityMapper activityMapper;
    @Autowired
    private VirtualQuotaService virtualQuotaService;
    @Autowired
    private VirtualWarehouseQuotaMapper quotaMapper;
    @Autowired
    private PresaleOrderStateLogMapper stateLogMapper;
    @Autowired
    private PresaleOrderStateMachine stateMachine;

    // ─────────────────────────────────────────
    // 工具方法
    // ─────────────────────────────────────────

    private String generateOrderNo() {
        return "PO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
    }

    private PresaleOrder getOrderOrThrow(Long orderId) {
        PresaleOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("预售订单不存在: orderId=" + orderId);
        return order;
    }

    /** 记录状态变更日志 */
    private void recordLog(PresaleOrder order, String action, String toStatus,
                           Long operatorId, String operatorType, String remark) {
        PresaleOrderStateLog stateLog = PresaleOrderStateMachine.buildLog(
                order.getId(), order.getPresaleOrderNo(),
                order.getStatus(), toStatus, action,
                operatorId, operatorType, remark);
        stateLogMapper.insert(stateLog);
    }

    // ─────────────────────────────────────────
    // 创建订单
    // ─────────────────────────────────────────

    @Override
    @Transactional
    public PresaleOrder createOrder(PresaleOrder order) {
        PresaleActivity activity = activityMapper.selectById(order.getPresaleActivityId());
        if (activity == null) throw new RuntimeException("预售活动不存在");
        String actStatus = activity.getStatus();
        boolean canOrder = "DEPOSIT_ACTIVE".equals(actStatus) || "BALANCE_ACTIVE".equals(actStatus)
                        || "ACTIVE".equals(actStatus) || "BALANCE".equals(actStatus);
        if (!canOrder) {
            throw new RuntimeException("预售活动未开启，当前状态: " + actStatus);
        }

        // 扣减虚拟仓配额（如无配额记录则降级为活动自身配额检查）
        Long quotaWarehouseId = activity.getVirtualWarehouseId();
        Long quotaProductId   = order.getProductId() != null ? order.getProductId() : 0L;
        VirtualWarehouseQuota qRecord = quotaMapper.selectOne(
                new LambdaQueryWrapper<VirtualWarehouseQuota>()
                        .eq(VirtualWarehouseQuota::getActivityId, activity.getId())
                        .eq(quotaWarehouseId != null, VirtualWarehouseQuota::getWarehouseId, quotaWarehouseId)
                        .eq(VirtualWarehouseQuota::getIsDeleted, 0)
                        .last("LIMIT 1"));
        int qty = order.getQuantity() != null ? order.getQuantity() : 1;
        if (qRecord != null) {
            quotaProductId   = qRecord.getProductId();
            quotaWarehouseId = qRecord.getWarehouseId();
            boolean success = virtualQuotaService.deductQuota(quotaWarehouseId, quotaProductId, activity.getId(), qty);
            if (!success) throw new RuntimeException("预售配额不足，活动已售完");
        } else {
            // 降级：直接用活动总配额做简单校验
            log.warn("活动 {} 未配置虚拟仓配额，使用活动自身配额兜底", activity.getId());
            int total   = activity.getTotalPresaleQty() != null ? activity.getTotalPresaleQty() : 0;
            int current = activity.getCurrentPresaleQty() != null ? activity.getCurrentPresaleQty() : 0;
            if (total > 0 && (current + qty) > total) {
                throw new RuntimeException("预售配额不足，剩余配额: " + (total - current));
            }
        }

        if (order.getPresaleOrderNo() == null) order.setPresaleOrderNo(generateOrderNo());
        order.setStatus(PresaleOrderStateMachine.DEPOSIT_PAID);
        if (order.getDepositPayTime() == null) order.setDepositPayTime(LocalDateTime.now());
        if (order.getBalanceDeadline() == null && activity.getBalanceEnd() != null) {
            order.setBalanceDeadline(activity.getBalanceEnd());
        }
        orderMapper.insert(order);

        // 更新活动已售数量
        activity.setCurrentPresaleQty((activity.getCurrentPresaleQty() != null ? activity.getCurrentPresaleQty() : 0)
                + (order.getQuantity() != null ? order.getQuantity() : 1));
        activityMapper.updateById(activity);

        // 记录创建日志
        recordLog(order, PresaleOrderStateMachine.ACTION_PAY_DEPOSIT,
                PresaleOrderStateMachine.DEPOSIT_PAID, order.getUserId(), "USER", "定金支付，订单创建");

        log.info("创建预售订单: {}, 活动: {}", order.getPresaleOrderNo(), activity.getActivityNo());
        return order;
    }

    // ─────────────────────────────────────────
    // 支付尾款
    // ─────────────────────────────────────────

    @Override
    @Transactional
    public void payBalance(Long orderId) {
        PresaleOrder order = getOrderOrThrow(orderId);
        String nextStatus = stateMachine.transition(order.getStatus(), PresaleOrderStateMachine.ACTION_PAY_BALANCE);

        if (order.getBalanceDeadline() != null && LocalDateTime.now().isAfter(order.getBalanceDeadline())) {
            throw new RuntimeException("尾款支付已超时，截止时间: " + order.getBalanceDeadline());
        }

        recordLog(order, PresaleOrderStateMachine.ACTION_PAY_BALANCE, nextStatus, null, "USER", "用户支付尾款");
        order.setStatus(nextStatus);
        order.setBalancePayTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 确认配额消费（reserved → confirmed）
        PresaleActivity activity = activityMapper.selectById(order.getPresaleActivityId());
        if (activity != null) {
            virtualQuotaService.confirmQuota(activity.getVirtualWarehouseId(),
                    order.getProductId(), activity.getId(),
                    order.getQuantity() != null ? order.getQuantity() : 1);
        }
        log.info("预售订单尾款已支付: {}", order.getPresaleOrderNo());
    }

    // ─────────────────────────────────────────
    // 单品发货
    // ─────────────────────────────────────────

    @Override
    @Transactional
    public void shipOrder(Long orderId, Long operatorId) {
        PresaleOrder order = getOrderOrThrow(orderId);
        String nextStatus = stateMachine.transition(order.getStatus(), PresaleOrderStateMachine.ACTION_SHIP);

        recordLog(order, PresaleOrderStateMachine.ACTION_SHIP, nextStatus,
                operatorId, "OPERATOR", "运营手动发货");
        order.setStatus(nextStatus);
        order.setShipTime(LocalDateTime.now());
        orderMapper.updateById(order);
        log.info("预售订单已发货: {}", order.getPresaleOrderNo());
    }

    // ─────────────────────────────────────────
    // 批量发货
    // ─────────────────────────────────────────

    @Override
    @Transactional
    public void batchShip(Long activityId) {
        LambdaQueryWrapper<PresaleOrder> wrapper = new LambdaQueryWrapper<PresaleOrder>()
                .eq(PresaleOrder::getPresaleActivityId, activityId)
                .eq(PresaleOrder::getStatus, PresaleOrderStateMachine.BALANCE_PAID);
        List<PresaleOrder> orders = orderMapper.selectList(wrapper);
        int count = 0;
        for (PresaleOrder order : orders) {
            try {
                recordLog(order, PresaleOrderStateMachine.ACTION_SHIP,
                        PresaleOrderStateMachine.SHIPPED, 0L, "SYSTEM", "活动批量发货");
                order.setStatus(PresaleOrderStateMachine.SHIPPED);
                order.setShipTime(LocalDateTime.now());
                orderMapper.updateById(order);
                count++;
            } catch (Exception e) {
                log.error("批量发货单条失败: {}", order.getPresaleOrderNo(), e);
            }
        }
        log.info("批量发货预售订单: 活动ID={}, 共{}单", activityId, count);
    }

    // ─────────────────────────────────────────
    // 确认收货
    // ─────────────────────────────────────────

    @Override
    @Transactional
    public void confirmReceipt(Long orderId, Long userId) {
        PresaleOrder order = getOrderOrThrow(orderId);
        String nextStatus = stateMachine.transition(order.getStatus(), PresaleOrderStateMachine.ACTION_CONFIRM);

        recordLog(order, PresaleOrderStateMachine.ACTION_CONFIRM, nextStatus,
                userId, "USER", "用户确认收货");
        order.setStatus(nextStatus);
        orderMapper.updateById(order);
        log.info("预售订单已确认收货: {}", order.getPresaleOrderNo());
    }

    // ─────────────────────────────────────────
    // 申请退款
    // ─────────────────────────────────────────

    @Override
    @Transactional
    public void applyRefund(Long orderId, String reason, Long operatorId, String operatorType) {
        PresaleOrder order = getOrderOrThrow(orderId);
        String nextStatus = stateMachine.transition(order.getStatus(), PresaleOrderStateMachine.ACTION_APPLY_REFUND);

        recordLog(order, PresaleOrderStateMachine.ACTION_APPLY_REFUND, nextStatus,
                operatorId, operatorType != null ? operatorType : "USER",
                "申请退款: " + (reason != null ? reason : "用户申请"));
        order.setStatus(nextStatus);
        orderMapper.updateById(order);
        log.info("预售订单申请退款: {}, 原因: {}", order.getPresaleOrderNo(), reason);
    }

    // ─────────────────────────────────────────
    // 审核退款通过
    // ─────────────────────────────────────────

    @Override
    @Transactional
    public void approveRefund(Long orderId, Long operatorId, String remark) {
        PresaleOrder order = getOrderOrThrow(orderId);
        String nextStatus = stateMachine.transition(order.getStatus(), PresaleOrderStateMachine.ACTION_APPROVE_REFUND);

        recordLog(order, PresaleOrderStateMachine.ACTION_APPROVE_REFUND, nextStatus,
                operatorId, "OPERATOR", "退款审核通过: " + (remark != null ? remark : ""));

        // 释放已确认的配额
        PresaleActivity activity = activityMapper.selectById(order.getPresaleActivityId());
        if (activity != null && (PresaleOrderStateMachine.BALANCE_PAID.equals(order.getStatus())
                || PresaleOrderStateMachine.SHIPPED.equals(order.getStatus()))) {
            try {
                virtualQuotaService.releaseQuota(activity.getVirtualWarehouseId(),
                        order.getProductId(), activity.getId(),
                        order.getQuantity() != null ? order.getQuantity() : 1);
            } catch (Exception e) {
                log.warn("退款配额释放失败（忽略）: {}", e.getMessage());
            }
        }

        order.setStatus(nextStatus);
        orderMapper.updateById(order);
        log.info("预售订单退款审核通过: {}", order.getPresaleOrderNo());
    }

    // ─────────────────────────────────────────
    // 审核退款拒绝
    // ─────────────────────────────────────────

    @Override
    @Transactional
    public void rejectRefund(Long orderId, Long operatorId, String remark) {
        PresaleOrder order = getOrderOrThrow(orderId);
        String nextStatus = stateMachine.transition(order.getStatus(), PresaleOrderStateMachine.ACTION_REJECT_REFUND);

        recordLog(order, PresaleOrderStateMachine.ACTION_REJECT_REFUND, nextStatus,
                operatorId, "OPERATOR", "退款审核拒绝: " + (remark != null ? remark : ""));
        order.setStatus(nextStatus);
        orderMapper.updateById(order);
        log.info("预售订单退款审核拒绝: {}", order.getPresaleOrderNo());
    }

    // ─────────────────────────────────────────
    // 取消订单
    // ─────────────────────────────────────────

    @Override
    @Transactional
    public void cancelOrder(Long orderId, String reason) {
        PresaleOrder order = getOrderOrThrow(orderId);
        String nextStatus = stateMachine.transition(order.getStatus(), PresaleOrderStateMachine.ACTION_CANCEL);

        String prevStatus = order.getStatus();
        recordLog(order, PresaleOrderStateMachine.ACTION_CANCEL, nextStatus,
                null, "USER", "用户取消: " + (reason != null ? reason : ""));
        order.setStatus(nextStatus);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(reason);
        orderMapper.updateById(order);

        // 释放配额（只有未确认支付的才回补）
        if (!PresaleOrderStateMachine.BALANCE_PAID.equals(prevStatus)) {
            PresaleActivity activity = activityMapper.selectById(order.getPresaleActivityId());
            if (activity != null) {
                virtualQuotaService.releaseQuota(activity.getVirtualWarehouseId(),
                        order.getProductId(), activity.getId(),
                        order.getQuantity() != null ? order.getQuantity() : 1);
            }
        }
        log.info("取消预售订单: {}, 原因: {}", order.getPresaleOrderNo(), reason);
    }

    // ─────────────────────────────────────────
    // 超时取消（定时任务）
    // ─────────────────────────────────────────

    @Override
    @Transactional
    @Scheduled(cron = "0 */10 * * * *")
    public int cancelTimeoutOrders() {
        LambdaQueryWrapper<PresaleOrder> wrapper = new LambdaQueryWrapper<PresaleOrder>()
                .in(PresaleOrder::getStatus, PresaleOrderStateMachine.DEPOSIT_PAID,
                        PresaleOrderStateMachine.BALANCE_PENDING)
                .lt(PresaleOrder::getBalanceDeadline, LocalDateTime.now());
        List<PresaleOrder> timeoutOrders = orderMapper.selectList(wrapper);
        int count = 0;
        for (PresaleOrder order : timeoutOrders) {
            try {
                recordLog(order, PresaleOrderStateMachine.ACTION_TIMEOUT,
                        PresaleOrderStateMachine.TIMEOUT_CANCELLED,
                        0L, "SYSTEM", "尾款支付超时，系统自动取消");
                order.setStatus(PresaleOrderStateMachine.TIMEOUT_CANCELLED);
                order.setCancelTime(LocalDateTime.now());
                order.setCancelReason("尾款支付超时，系统自动取消");
                orderMapper.updateById(order);
                PresaleActivity activity = activityMapper.selectById(order.getPresaleActivityId());
                if (activity != null) {
                    virtualQuotaService.releaseQuota(activity.getVirtualWarehouseId(),
                            order.getProductId(), activity.getId(),
                            order.getQuantity() != null ? order.getQuantity() : 1);
                }
                count++;
            } catch (Exception e) {
                log.error("超时取消预售订单失败: {}", order.getPresaleOrderNo(), e);
            }
        }
        if (count > 0) log.info("超时取消预售订单: {}条", count);
        return count;
    }

    // ─────────────────────────────────────────
    // 查询
    // ─────────────────────────────────────────

    @Override
    public IPage<PresaleOrder> page(Page<PresaleOrder> page, Long activityId, Long userId, String status) {
        LambdaQueryWrapper<PresaleOrder> wrapper = new LambdaQueryWrapper<PresaleOrder>()
                .eq(activityId != null, PresaleOrder::getPresaleActivityId, activityId)
                .eq(userId != null, PresaleOrder::getUserId, userId);
        if (status != null && !status.isBlank()) {
            List<String> statusList = Arrays.asList(status.split(","));
            if (statusList.size() == 1) {
                wrapper.eq(PresaleOrder::getStatus, statusList.get(0).trim());
            } else {
                wrapper.in(PresaleOrder::getStatus, statusList.stream().map(String::trim).toList());
            }
        }
        wrapper.orderByDesc(PresaleOrder::getCreateTime);
        return orderMapper.selectPage(page, wrapper);
    }

    @Override
    public List<PresaleOrder> listByUser(Long userId) {
        return orderMapper.selectList(new LambdaQueryWrapper<PresaleOrder>()
                .eq(PresaleOrder::getUserId, userId)
                .orderByDesc(PresaleOrder::getCreateTime));
    }

    @Override
    public Map<String, Object> getOrderStats(Long activityId) {
        LambdaQueryWrapper<PresaleOrder> all = new LambdaQueryWrapper<PresaleOrder>()
                .eq(PresaleOrder::getPresaleActivityId, activityId);
        List<PresaleOrder> orders = orderMapper.selectList(all);

        Map<String, Long> statusCount = new HashMap<>();
        BigDecimal totalDeposit = BigDecimal.ZERO;
        BigDecimal totalBalance = BigDecimal.ZERO;
        for (PresaleOrder o : orders) {
            statusCount.merge(o.getStatus(), 1L, Long::sum);
            if (o.getDepositAmount() != null) totalDeposit = totalDeposit.add(o.getDepositAmount());
            if (PresaleOrderStateMachine.BALANCE_PAID.equals(o.getStatus())
                    || PresaleOrderStateMachine.SHIPPED.equals(o.getStatus())
                    || PresaleOrderStateMachine.COMPLETED.equals(o.getStatus())) {
                if (o.getBalanceAmount() != null) totalBalance = totalBalance.add(o.getBalanceAmount());
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOrders", orders.size());
        stats.put("statusBreakdown", statusCount);
        stats.put("totalDepositCollected", totalDeposit);
        stats.put("totalBalanceCollected", totalBalance);
        stats.put("totalRevenue", totalDeposit.add(totalBalance));
        // 退款相关统计
        stats.put("refundPendingCount", statusCount.getOrDefault(PresaleOrderStateMachine.REFUND_PENDING, 0L));
        stats.put("refundDoneCount", statusCount.getOrDefault(PresaleOrderStateMachine.REFUND_DONE, 0L));
        stats.put("completedCount", statusCount.getOrDefault(PresaleOrderStateMachine.COMPLETED, 0L));
        return stats;
    }

    @Override
    public List<PresaleOrderStateLog> getStateLogs(Long orderId) {
        return stateLogMapper.selectList(
                new LambdaQueryWrapper<PresaleOrderStateLog>()
                        .eq(PresaleOrderStateLog::getOrderId, orderId)
                        .orderByAsc(PresaleOrderStateLog::getCreateTime));
    }

    @Override
    public Map<String, Object> getOrderDetail(Long orderId) {
        PresaleOrder order = getOrderOrThrow(orderId);
        List<PresaleOrderStateLog> logs = getStateLogs(orderId);
        Set<String> actions = stateMachine.availableActions(order.getStatus());

        Map<String, Object> detail = new HashMap<>();
        detail.put("order", order);
        detail.put("stateLogs", logs);
        detail.put("availableActions", actions);
        detail.put("statusLabel", PresaleOrderStateMachine.getStatusLabel(order.getStatus()));
        detail.put("isTerminal", stateMachine.isTerminalState(order.getStatus()));
        return detail;
    }
}
