package com.platform.module.sales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.sales.entity.SalesDeliveryTrack;

import java.util.List;

/**
 * 销售发货物流轨迹Service接口
 *
 * @author platform
 * @since 2026-02-10
 */
public interface SalesDeliveryTrackService extends IService<SalesDeliveryTrack> {

    /**
     * 查询发货单的物流轨迹
     *
     * @param deliveryId 发货单ID
     * @return 物流轨迹列表
     */
    List<SalesDeliveryTrack> listByDeliveryId(Long deliveryId);

    /**
     * 同步物流状态（调用第三方物流API）
     *
     * @param deliveryId 发货单ID
     * @return 是否成功
     */
    boolean syncLogisticsStatus(Long deliveryId);

    /**
     * 获取最新物流轨迹
     *
     * @param deliveryId 发货单ID
     * @return 最新轨迹
     */
    SalesDeliveryTrack getLatestTrack(Long deliveryId);
}
