package com.platform.module.sales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.sales.entity.SalesDelivery;

import java.util.List;
import java.util.Map;

/**
 * 销售发货单Service接口
 *
 * @author platform
 * @since 2026-02-10
 */
public interface SalesDeliveryService extends IService<SalesDelivery> {

    /**
     * 根据出库单创建发货单
     *
     * @param outboundId 出库单ID
     * @return 发货单ID
     */
    Long createFromOutbound(Long outboundId);

    /**
     * 发货确认（录入物流信息）
     *
     * @param deliveryId 发货单ID
     * @param logisticsCompany 物流公司
     * @param logisticsNo 物流单号
     * @param logisticsCode 物流公司编码
     * @return 是否成功
     */
    boolean confirmShipment(Long deliveryId, String logisticsCompany, String logisticsNo, String logisticsCode);

    /**
     * 签收确认
     *
     * @param deliveryId 发货单ID
     * @param confirmUser 签收人
     * @return 是否成功
     */
    boolean confirmReceive(Long deliveryId, String confirmUser);

    /**
     * 根据订单ID查询发货单列表
     *
     * @param orderId 订单ID
     * @return 发货单列表
     */
    List<SalesDelivery> listByOrderId(Long orderId);

    /**
     * 获取发货单详情（含明细）
     *
     * @param deliveryId 发货单ID
     * @return 发货单详情
     */
    Map<String, Object> getDeliveryDetail(Long deliveryId);

    /**
     * 取消发货单
     *
     * @param deliveryId 发货单ID
     * @return 是否成功
     */
    boolean cancelDelivery(Long deliveryId);
}
