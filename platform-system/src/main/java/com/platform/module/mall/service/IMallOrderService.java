package com.platform.module.mall.service;

import com.platform.module.mall.dto.*;

import java.util.List;

/**
 * 订单服务接口
 *
 * @author platform
 * @since 2026-01-18
 */
public interface IMallOrderService {
    
    /**
     * 确认订单（计算金额、运费等）
     * 
     * @param request 确认请求
     * @param userId 用户ID
     * @return 订单确认信息
     */
    OrderConfirmVO confirmOrder(OrderConfirmRequest request, Long userId);
    
    /**
     * 提交订单
     * 
     * @param request 订单提交请求
     * @param userId 用户ID
     * @return 订单ID
     */
    Long submitOrder(OrderSubmitRequest request, Long userId);
    
    /**
     * 查询订单列表
     * 
     * @param userId 用户ID
     * @param orderStatus 订单状态（可选）
     * @return 订单列表
     */
    List<OrderListVO> getOrderList(Long userId, Integer orderStatus);
    
    /**
     * 查询订单详情
     * 
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 订单详情
     */
    OrderDetailVO getOrderDetail(Long orderId, Long userId);
    
    /**
     * 支付订单
     * 
     * @param request 支付请求
     * @param userId 用户ID
     * @return 支付参数
     */
    Object payOrder(OrderPayRequest request, Long userId);
    
    /**
     * 支付成功回调
     * 
     * @param orderId 订单ID
     * @param transactionId 交易号
     */
    void paymentSuccess(Long orderId, String transactionId);
    
    /**
     * 取消订单
     * 
     * @param orderId 订单ID
     * @param userId 用户ID
     */
    void cancelOrder(Long orderId, Long userId);
    
    /**
     * 确认收货
     * 
     * @param orderId 订单ID
     * @param userId 用户ID
     */
    void confirmReceipt(Long orderId, Long userId);
}
