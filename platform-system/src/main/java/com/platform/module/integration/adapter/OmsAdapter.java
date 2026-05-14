package com.platform.module.integration.adapter;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * OMS（电商订单管理系统）适配器标准接口
 * 对接各类 ERP/OMS 系统（马帮、旺店通、店小秘、管易云等）
 * 职责：从平台拉取订单、推送发货状态
 *
 * 已知实现：WdtOmsAdapter（旺店通OMS，存档兼容）、GenericOmsAdapter（通用实现）
 */
public interface OmsAdapter {

    /**
     * 适配器标识
     */
    String getProviderCode();

    /**
     * 适配器名称，如"马帮ERP"、"旺店通"、"店小秘"
     */
    String getProviderName();

    /**
     * 测试连通性
     */
    boolean testConnection();

    // ==================== 订单拉取 ====================

    /**
     * 拉取指定时间段内的新订单
     * @param from 开始时间
     * @param to   结束时间
     * @return 标准化订单列表，每个 Map 必须含 orderNo/platform/buyerName/totalAmount/items
     */
    List<Map<String, Object>> pullOrders(Date from, Date to);

    /**
     * 按订单号查询单个订单详情
     */
    Map<String, Object> getOrderDetail(String orderNo);

    /**
     * 拉取待审单列表（手工触发审核场景）
     */
    List<Map<String, Object>> pullPendingOrders(int pageNum, int pageSize);

    // ==================== 状态推送 ====================

    /**
     * 推送订单发货状态到OMS
     * @param orderNo       OMS订单号
     * @param waybillNo     运单号
     * @param carrierCode   承运商编码（如 SF/YTO/ZTO）
     * @param shipTime      发货时间
     */
    WmsAdapter.AdapterResult pushShipStatus(String orderNo, String waybillNo,
                                            String carrierCode, Date shipTime);

    /**
     * 推送订单取消状态
     */
    WmsAdapter.AdapterResult pushCancelStatus(String orderNo, String reason);

    /**
     * 推送退款状态
     */
    WmsAdapter.AdapterResult pushRefundStatus(String orderNo, String refundNo, String status);

    // ==================== 商品/库存 ====================

    /**
     * 推送库存到OMS平台（用于多平台库存同步）
     * @param skuCode    平台SKU编码
     * @param quantity   可用库存数量
     */
    WmsAdapter.AdapterResult pushStock(String skuCode, Integer quantity);

    /**
     * 批量推送库存
     * @param stockList key=skuCode, value=quantity
     */
    WmsAdapter.AdapterResult batchPushStock(Map<String, Integer> stockList);

    /**
     * 同步商品主数据到OMS
     */
    WmsAdapter.AdapterResult syncProduct(String productCode, String productName,
                                         Map<String, Object> extraFields);

    // ==================== 回调注册 ====================

    /**
     * 注册Webhook回调地址（部分OMS支持主动推送）
     * @param callbackUrl 中台回调地址
     * @param events      订阅的事件类型，如 ["order.create","order.pay","refund"]
     */
    WmsAdapter.AdapterResult registerWebhook(String callbackUrl, List<String> events);
}
