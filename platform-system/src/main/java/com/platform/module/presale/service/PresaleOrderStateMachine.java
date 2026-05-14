package com.platform.module.presale.service;

import com.platform.module.presale.entity.PresaleOrderStateLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 预售订单状态机 —— 预售全链路防超卖核心
 *
 * 状态流转图：
 *
 *   DEPOSIT_PAID ──支付尾款──▶ BALANCE_PAID
 *        │                          │
 *        │ 申请退款                  │ 单品/批量发货
 *        ▼                          ▼
 *   REFUND_PENDING ◀─申请退款── SHIPPED
 *        │                          │
 *   审核通过│  审核拒绝               │ 确认收货
 *        │                          ▼
 *   REFUND_DONE  REFUND_REJECTED  COMPLETED
 *
 *   任意状态 ──超时/主动─▶ USER_CANCELLED / TIMEOUT_CANCELLED
 */
@Slf4j
@Component
public class PresaleOrderStateMachine {

    // 所有合法状态
    public static final String DEPOSIT_PAID       = "DEPOSIT_PAID";
    public static final String BALANCE_PENDING    = "BALANCE_PENDING";  // 尾款待支付（定金期结束后）
    public static final String BALANCE_PAID       = "BALANCE_PAID";
    public static final String SHIPPED            = "SHIPPED";
    public static final String COMPLETED          = "COMPLETED";
    public static final String REFUND_PENDING     = "REFUND_PENDING";   // 退款审核中
    public static final String REFUND_DONE        = "REFUND_DONE";      // 退款完成
    public static final String REFUND_REJECTED    = "REFUND_REJECTED";  // 退款拒绝
    public static final String USER_CANCELLED     = "USER_CANCELLED";
    public static final String TIMEOUT_CANCELLED  = "TIMEOUT_CANCELLED";

    // 动作（事件）定义
    public static final String ACTION_PAY_DEPOSIT   = "PAY_DEPOSIT";
    public static final String ACTION_PAY_BALANCE   = "PAY_BALANCE";
    public static final String ACTION_SHIP          = "SHIP";
    public static final String ACTION_CONFIRM       = "CONFIRM_RECEIPT";
    public static final String ACTION_APPLY_REFUND  = "APPLY_REFUND";
    public static final String ACTION_APPROVE_REFUND= "APPROVE_REFUND";
    public static final String ACTION_REJECT_REFUND = "REJECT_REFUND";
    public static final String ACTION_CANCEL        = "CANCEL";
    public static final String ACTION_TIMEOUT       = "TIMEOUT";

    /**
     * 合法状态转换表：Map<fromStatus, Map<action, toStatus>>
     */
    private static final Map<String, Map<String, String>> TRANSITION_TABLE = new HashMap<>();

    static {
        // 定金已付 → 支付尾款 → 尾款已付
        put(DEPOSIT_PAID,      ACTION_PAY_BALANCE,    BALANCE_PAID);
        // 定金已付 → 取消
        put(DEPOSIT_PAID,      ACTION_CANCEL,         USER_CANCELLED);
        put(DEPOSIT_PAID,      ACTION_TIMEOUT,        TIMEOUT_CANCELLED);

        // 待付尾款 → 支付尾款 → 尾款已付
        put(BALANCE_PENDING,   ACTION_PAY_BALANCE,    BALANCE_PAID);
        put(BALANCE_PENDING,   ACTION_CANCEL,         USER_CANCELLED);
        put(BALANCE_PENDING,   ACTION_TIMEOUT,        TIMEOUT_CANCELLED);

        // 尾款已付 → 发货 → 已发货
        put(BALANCE_PAID,      ACTION_SHIP,           SHIPPED);
        // 尾款已付 → 申请退款
        put(BALANCE_PAID,      ACTION_APPLY_REFUND,   REFUND_PENDING);

        // 已发货 → 确认收货 → 已完成
        put(SHIPPED,           ACTION_CONFIRM,        COMPLETED);
        // 已发货 → 申请退款
        put(SHIPPED,           ACTION_APPLY_REFUND,   REFUND_PENDING);

        // 退款审核中 → 审核通过/拒绝
        put(REFUND_PENDING,    ACTION_APPROVE_REFUND, REFUND_DONE);
        put(REFUND_PENDING,    ACTION_REJECT_REFUND,  REFUND_REJECTED);

        // 退款被拒绝 → 可重新申请
        put(REFUND_REJECTED,   ACTION_APPLY_REFUND,   REFUND_PENDING);
    }

    private static void put(String from, String action, String to) {
        TRANSITION_TABLE.computeIfAbsent(from, k -> new HashMap<>()).put(action, to);
    }

    /**
     * 执行状态转换
     * @return 新状态
     * @throws IllegalStateException 非法转换
     */
    public String transition(String currentStatus, String action) {
        Map<String, String> actions = TRANSITION_TABLE.get(currentStatus);
        if (actions == null || !actions.containsKey(action)) {
            throw new IllegalStateException(
                String.format("非法状态转换: [%s] --[%s]--> ?  (当前状态不允许此操作)",
                    currentStatus, action));
        }
        String nextStatus = actions.get(action);
        log.info("状态机转换: {} --[{}]--> {}", currentStatus, action, nextStatus);
        return nextStatus;
    }

    /**
     * 验证转换是否合法（不执行，只校验）
     */
    public boolean canTransition(String currentStatus, String action) {
        Map<String, String> actions = TRANSITION_TABLE.get(currentStatus);
        return actions != null && actions.containsKey(action);
    }

    /**
     * 获取当前状态可执行的所有动作
     */
    public Set<String> availableActions(String currentStatus) {
        Map<String, String> actions = TRANSITION_TABLE.get(currentStatus);
        return actions != null ? actions.keySet() : Collections.emptySet();
    }

    /**
     * 判断是否为终态
     */
    public boolean isTerminalState(String status) {
        return COMPLETED.equals(status)
            || REFUND_DONE.equals(status)
            || USER_CANCELLED.equals(status)
            || TIMEOUT_CANCELLED.equals(status);
    }

    /**
     * 判断是否可以取消
     */
    public boolean canCancel(String status) {
        return canTransition(status, ACTION_CANCEL);
    }

    /**
     * 状态中文名称
     */
    public static String getStatusLabel(String status) {
        return switch (status) {
            case DEPOSIT_PAID      -> "定金已付";
            case BALANCE_PENDING   -> "待付尾款";
            case BALANCE_PAID      -> "尾款已付";
            case SHIPPED           -> "已发货";
            case COMPLETED         -> "已完成";
            case REFUND_PENDING    -> "退款审核中";
            case REFUND_DONE       -> "退款完成";
            case REFUND_REJECTED   -> "退款拒绝";
            case USER_CANCELLED    -> "用户取消";
            case TIMEOUT_CANCELLED -> "超时取消";
            default                -> status;
        };
    }

    /**
     * 构建状态日志对象（不含orderId/presaleOrderNo，由调用方填充）
     */
    public static PresaleOrderStateLog buildLog(
            Long orderId, String presaleOrderNo,
            String fromStatus, String toStatus, String action,
            Long operatorId, String operatorType, String remark) {
        PresaleOrderStateLog log = new PresaleOrderStateLog();
        log.setOrderId(orderId);
        log.setPresaleOrderNo(presaleOrderNo);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setAction(action);
        log.setOperatorId(operatorId != null ? operatorId : 0L);
        log.setOperatorType(operatorType != null ? operatorType : "SYSTEM");
        log.setRemark(remark);
        return log;
    }
}
