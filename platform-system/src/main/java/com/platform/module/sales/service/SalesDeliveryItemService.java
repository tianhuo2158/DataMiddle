package com.platform.module.sales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.sales.entity.SalesDeliveryItem;

import java.util.List;

/**
 * 销售发货明细Service接口
 *
 * @author platform
 * @since 2026-02-10
 */
public interface SalesDeliveryItemService extends IService<SalesDeliveryItem> {

    /**
     * 根据发货单ID查询明细列表
     *
     * @param deliveryId 发货单ID
     * @return 明细列表
     */
    List<SalesDeliveryItem> listByDeliveryId(Long deliveryId);

    /**
     * 批量保存发货明细
     *
     * @param items 明细列表
     * @return 是否成功
     */
    boolean batchSave(List<SalesDeliveryItem> items);
}
