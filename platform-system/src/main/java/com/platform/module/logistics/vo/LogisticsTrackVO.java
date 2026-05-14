package com.platform.module.logistics.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物流轨迹VO
 *
 * @author system
 * @since 2026-01-26
 */
@Data
public class LogisticsTrackVO {

    /**
     * 物流单号
     */
    private String trackingNo;

    /**
     * 物流公司编码
     */
    private String companyCode;

    /**
     * 物流公司名称
     */
    private String companyName;

    /**
     * 物流状态
     */
    private String logisticsState;

    /**
     * 物流状态描述
     */
    private String logisticsStateDesc;

    /**
     * 轨迹列表
     */
    private List<TraceItem> traceList;

    /**
     * 最后更新时间
     */
    private LocalDateTime lastUpdateTime;

    @Data
    public static class TraceItem {
        /**
         * 轨迹时间
         */
        private LocalDateTime traceTime;

        /**
         * 轨迹描述
         */
        private String traceDesc;

        /**
         * 轨迹地点
         */
        private String traceLocation;

        /**
         * 操作人
         */
        private String operator;
    }
}
