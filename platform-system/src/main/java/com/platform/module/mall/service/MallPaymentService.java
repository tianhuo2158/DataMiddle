package com.platform.module.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.dto.PaymentCallbackRequest;
import com.platform.module.mall.dto.PaymentCreateRequest;
import com.platform.module.mall.vo.PaymentVO;

/**
 * 支付服务接口
 *
 * @author platform
 * @since 2026-02-08
 */
public interface MallPaymentService {

    /**
     * 创建支付记录
     */
    Long createPayment(PaymentCreateRequest request);

    /**
     * 支付回调处理
     */
    void handlePaymentCallback(PaymentCallbackRequest request);

    /**
     * 查询支付记录详情
     */
    PaymentVO getPaymentDetail(Long paymentId);

    /**
     * 根据订单号查询支付记录
     */
    PaymentVO getPaymentByOrderNo(String orderNo);

    /**
     * 分页查询支付记录
     */
    IPage<PaymentVO> getPaymentPage(Page<PaymentVO> page, String orderNo, Integer payStatus, Long userId);

    /**
     * 取消支付
     */
    void cancelPayment(Long paymentId, Long userId);
}
