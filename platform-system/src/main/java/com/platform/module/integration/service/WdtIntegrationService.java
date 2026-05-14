package com.platform.module.integration.service;

import com.platform.module.integration.dto.wdt.WdtSalesOrderDTO;

/**
 * 旺店通集成服务
 */
public interface WdtIntegrationService {

    /**
     * 同步商品到旺店通
     */
    void syncProduct(Long productId);

    /**
     * 批量同步商品到旺店通
     */
    void batchSyncProducts();

    /**
     * 接收旺店通销售订单
     */
    void receiveSalesOrder(WdtSalesOrderDTO orderDTO);
}
