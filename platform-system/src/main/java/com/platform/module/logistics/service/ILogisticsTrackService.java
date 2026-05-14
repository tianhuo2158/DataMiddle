package com.platform.module.logistics.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.logistics.dto.LogisticsTrackQueryDTO;
import com.platform.module.logistics.entity.LogisticsTrack;
import com.platform.module.logistics.vo.LogisticsTrackVO;

/**
 * 物流跟踪服务接口
 *
 * @author system
 * @since 2026-01-26
 */
public interface ILogisticsTrackService extends IService<LogisticsTrack> {

    /**
     * 查询物流轨迹（实时查询，从快递鸟API）
     * 
     * @param queryDTO 查询条件
     * @return 物流轨迹VO
     */
    LogisticsTrackVO queryTrack(LogisticsTrackQueryDTO queryDTO);

    /**
     * 根据物流单号查询轨迹（从数据库缓存）
     * 
     * @param trackingNo 物流单号
     * @return 物流轨迹VO
     */
    LogisticsTrackVO getByTrackingNo(String trackingNo);

    /**
     * 根据出库单ID查询物流轨迹
     * 
     * @param deliveryId 出库单ID
     * @return 物流轨迹VO
     */
    LogisticsTrackVO getByDeliveryId(Long deliveryId);

    /**
     * 刷新物流轨迹（从第三方API更新到数据库）
     * 
     * @param trackingNo 物流单号
     * @return 是否成功
     */
    boolean refreshTrack(String trackingNo);

    /**
     * 批量刷新物流轨迹（定时任务使用）
     * 
     * @return 刷新的数量
     */
    int batchRefreshTracks();

    /**
     * 订阅物流推送（注册到快递鸟）
     * 
     * @param trackingNo 物流单号
     * @param companyCode 物流公司编码
     * @return 是否成功
     */
    boolean subscribeTrack(String trackingNo, String companyCode);
}
