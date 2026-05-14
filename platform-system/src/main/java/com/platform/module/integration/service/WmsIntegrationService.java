package com.platform.module.integration.service;

import com.platform.module.integration.dto.wms.WmsCallbackDTO;
import com.platform.module.integration.dto.wms.WmsInboundOrderDTO;
import com.platform.module.integration.dto.wms.WmsOutboundOrderDTO;

/**
 * WMS集成服务接口
 *
 * @author platform
 * @since 2026-01-03
 */
public interface WmsIntegrationService {

    /**
     * 同步商品到WMS
     *
     * @param productId 商品ID
     */
    void syncProduct(Long productId);

    /**
     * 批量同步商品到WMS
     */
    void batchSyncProducts();

    /**
     * 创建入库单
     *
     * @param orderDTO 入库单DTO
     */
    void createInboundOrder(WmsInboundOrderDTO orderDTO);

    /**
     * 创建出库单
     *
     * @param orderDTO 出库单DTO
     */
    void createOutboundOrder(WmsOutboundOrderDTO orderDTO);

    /**
     * 接收WMS入库回调
     *
     * @param callbackDTO 回调数据
     */
    void receiveInboundCallback(WmsCallbackDTO callbackDTO);

    /**
     * 接收WMS出库回调
     *
     * @param callbackDTO 回调数据
     */
    void receiveOutboundCallback(WmsCallbackDTO callbackDTO);

    /**
     * 推送入库单到WMS
     *
     * @param orderNo 采购订单号
     */
    void pushReceipt(String orderNo);

    /**
     * 推送出库单到WMS
     *
     * @param orderNo 销售订单号
     */
    void pushDelivery(String orderNo);

    /**
     * 查询WMS库存
     *
     * @param productCode 商品编码
     * @return 库存数量
     */
    Integer queryStock(String productCode);
}
