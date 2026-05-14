package com.platform.module.logistics.service;

import com.platform.module.logistics.vo.LogisticsTrackVO;

/**
 * 快递鸟API服务接口
 *
 * @author system
 * @since 2026-01-26
 */
public interface IKdniaoApiService {

    /**
     * 查询物流轨迹（即时查询接口）
     * 
     * @param trackingNo 物流单号
     * @param companyCode 物流公司编码
     * @return 物流轨迹VO
     */
    LogisticsTrackVO queryTrack(String trackingNo, String companyCode);

    /**
     * 订阅物流推送（推送接口）
     * 
     * @param trackingNo 物流单号
     * @param companyCode 物流公司编码
     * @return 是否成功
     */
    boolean subscribe(String trackingNo, String companyCode);

    /**
     * 物流推送回调处理（接收快递鸟推送）
     * 
     * @param requestData 推送数据
     * @return 处理结果
     */
    String handleCallback(String requestData);
}
