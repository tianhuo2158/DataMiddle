package com.platform.module.presale.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.presale.entity.PresaleOrder;
import com.platform.module.presale.entity.PresaleOrderStateLog;

import java.util.List;
import java.util.Map;

public interface PresaleOrderService {

    /** 创建预售订单（支付定金后调用） */
    PresaleOrder createOrder(PresaleOrder order);

    /** 支付尾款 */
    void payBalance(Long orderId);

    /** 单品发货（运营手动）*/
    void shipOrder(Long orderId, Long operatorId);

    /** 批量发货（活动维度，发货所有尾款已付订单）*/
    void batchShip(Long activityId);

    /** 用户确认收货 */
    void confirmReceipt(Long orderId, Long userId);

    /** 申请退款（用户/运营均可发起） */
    void applyRefund(Long orderId, String reason, Long operatorId, String operatorType);

    /** 审核退款通过 */
    void approveRefund(Long orderId, Long operatorId, String remark);

    /** 审核退款拒绝 */
    void rejectRefund(Long orderId, Long operatorId, String remark);

    /** 取消订单（用户主动取消）*/
    void cancelOrder(Long orderId, String reason);

    /** 超时取消（定时任务调用） */
    int cancelTimeoutOrders();

    /** 分页查询 */
    IPage<PresaleOrder> page(Page<PresaleOrder> page, Long activityId, Long userId, String status);

    /** 查询用户的预售订单 */
    List<PresaleOrder> listByUser(Long userId);

    /** 统计活动订单数据 */
    Map<String, Object> getOrderStats(Long activityId);

    /** 查询订单状态变更日志 */
    List<PresaleOrderStateLog> getStateLogs(Long orderId);

    /** 查询订单详情（含当前可用操作） */
    Map<String, Object> getOrderDetail(Long orderId);
}
