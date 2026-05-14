package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 出库异常实体
 *
 * @author system
 * @since 2026-01-26
 */
@Data
@TableName("delivery_exception")
public class DeliveryException {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 异常单号
     */
    private String exceptionNo;

    /**
     * 出库单ID
     */
    private Long deliveryId;

    /**
     * 出库单号
     */
    private String deliveryNo;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 异常类型：DAMAGED/LOST/REJECTED/ADDRESS_ERROR/NOT_AT_HOME/OTHER
     */
    private String exceptionType;

    /**
     * 异常类型描述
     */
    private String exceptionTypeDesc;

    /**
     * 异常描述
     */
    private String exceptionDesc;

    /**
     * 异常照片（多个URL逗号分隔）
     */
    private String exceptionImages;

    /**
     * 上报人
     */
    private String reporter;

    /**
     * 上报时间
     */
    private LocalDateTime reportTime;

    /**
     * 状态：0-待处理 1-处理中 2-已解决 3-已关闭
     */
    private Integer status;

    /**
     * 解决方案
     */
    private String solution;

    /**
     * 处理人
     */
    private String handler;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 关闭原因
     */
    private String closeReason;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    private LocalDateTime updatedTime;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 删除标记：0-未删除 1-已删除
     */
    @TableLogic
    private Integer isDeleted;
}
