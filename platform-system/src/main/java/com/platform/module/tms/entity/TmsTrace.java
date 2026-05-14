package com.platform.module.tms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * TMS物流轨迹表
 *
 * @author platform
 * @since 2026-01-12
 */
@Data
@TableName("tms_trace")
public class TmsTrace {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 配送单ID */
    private Long deliveryOrderId;

    /** 运单号 */
    private String waybillNo;

    /**
     * 轨迹状态
     * COLLECTED-已揽收 IN_TRANSIT-运输中 ARRIVED-到达网点
     * OUT_FOR_DELIVERY-派送中 DELIVERED-已签收 EXCEPTION-异常
     */
    private String traceStatus;

    /** 轨迹描述 */
    private String traceDesc;

    /** 轨迹地点 */
    private String traceLocation;

    /** 操作员/快递员 */
    private String operator;

    /** 操作时间 */
    private LocalDateTime traceTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
