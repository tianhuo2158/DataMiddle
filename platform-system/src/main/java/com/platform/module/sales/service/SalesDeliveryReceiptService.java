package com.platform.module.sales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.sales.dto.ReceiptDTO;
import com.platform.module.sales.entity.SalesDeliveryReceipt;

/**
 * 销售发货签收Service
 *
 * @author Platform
 * @date 2026-01-26
 */
public interface SalesDeliveryReceiptService extends IService<SalesDeliveryReceipt> {

    /**
     * 确认签收
     *
     * @param receiptDTO 签收信息
     * @return 是否成功
     */
    boolean confirmReceipt(ReceiptDTO receiptDTO);

    /**
     * 根据发货单ID查询签收记录
     *
     * @param deliveryId 发货单ID
     * @return 签收记录
     */
    SalesDeliveryReceipt getByDeliveryId(Long deliveryId);
}
