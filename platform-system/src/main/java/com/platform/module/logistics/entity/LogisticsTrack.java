package com.platform.module.logistics.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物流轨迹实体
 *
 * @author system
 * @since 2026-01-26
 */
@Data
@TableName("logistics_trace")
public class LogisticsTrack {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 出库单ID
     */
    private Long deliveryId;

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
     * 物流状态：NO_TRACK/RECEIVED/IN_TRANSIT/DELIVERING/DELIVERED/PROBLEM
     */
    private String logisticsState;

    /**
     * 物流状态描述
     */
    private String logisticsStateDesc;

    /**
     * 物流轨迹JSON（完整数据）
     */
    private String traceContent;

    /**
     * 最新轨迹时间
     */
    private LocalDateTime lastTraceTime;

    /**
     * 最新轨迹描述
     */
    private String lastTraceDesc;

    /**
     * 最后更新时间
     */
    private LocalDateTime lastUpdateTime;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;
}
