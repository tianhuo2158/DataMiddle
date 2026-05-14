package com.platform.module.logistics.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物流轨迹明细实体
 *
 * @author system
 * @since 2026-01-26
 */
@Data
@TableName("logistics_trace_detail")
public class LogisticsTraceDetail {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 物流轨迹ID
     */
    private Long traceId;

    /**
     * 物流单号
     */
    private String trackingNo;

    /**
     * 轨迹时间
     */
    private LocalDateTime traceTime;

    /**
     * 轨迹状态
     */
    private String traceStatus;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;
}
