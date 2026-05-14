package com.platform.module.oms.service.push;

import com.platform.module.oms.dto.OrderPushResult;

/**
 * 订单推送服务接口
 */
public interface IOrderPushService {
    
    /**
     * 推送OMS订单到数据中心
     * 
     * @param omsOrderId OMS订单ID
     * @return 推送结果
     */
    OrderPushResult pushOrderToPlatform(Long omsOrderId);
    
    /**
     * 批量推送订单
     * 
     * @param omsOrderIds OMS订单ID列表
     * @return 成功数量
     */
    int batchPushOrders(java.util.List<Long> omsOrderIds);
    
    /**
     * 重试推送失败的订单
     * 
     * @param omsOrderId OMS订单ID
     * @return 推送结果
     */
    OrderPushResult retryPushOrder(Long omsOrderId);
}
