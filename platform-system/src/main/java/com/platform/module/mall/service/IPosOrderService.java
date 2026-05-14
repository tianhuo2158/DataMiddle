package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.PosOrder;

import java.util.List;
import java.util.Map;

/**
 * POS门店集成 Service
 */
public interface IPosOrderService {

    /**
     * POS订单推送接入（核心入口）
     * @param request POS请求数据（包含phone/cardNo/items/payment/storeId等）
     * @return 处理结果（orderId、earnedPoints、memberLevel、availablePoints）
     */
    Map<String, Object> pushPosOrder(Map<String, Object> request);

    /**
     * 核销码校验（POS扫码时调用，验证券是否有效）
     * @return 验证结果（valid、couponName、discountAmount、memberId等）
     */
    Map<String, Object> verifyCouponCode(String couponCode, Long storeId);

    /**
     * 查询门店订单列表（分页）
     */
    Page<PosOrder> pageByStore(int current, int size, Long storeId, String status);

    /**
     * 查询会员的POS消费记录
     */
    List<PosOrder> getMemberPosOrders(Long memberId);

    /**
     * POS订单退款处理
     */
    void refundPosOrder(String posOrderNo, String reason);

    /**
     * 门店销售汇总统计
     */
    Map<String, Object> getStoreSummary(Long storeId, String startDate, String endDate);
}
