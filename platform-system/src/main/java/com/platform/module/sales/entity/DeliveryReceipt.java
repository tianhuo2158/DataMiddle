package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 签收记录实体
 *
 * @author system
 * @since 2026-01-26
 */
@Data
@TableName("delivery_receipt")
public class DeliveryReceipt {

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
     * 签收人
     */
    private String signPerson;

    /**
     * 签收人电话
     */
    private String signPhone;

    /**
     * 签收时间
     */
    private LocalDateTime signTime;

    /**
     * 签收地点
     */
    private String signLocation;

    /**
     * 签收照片URL
     */
    private String signImage;

    /**
     * 签收类型：NORMAL/PROXY/REJECTION
     */
    private String signType;

    /**
     * 签收备注
     */
    private String signRemark;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;
}
