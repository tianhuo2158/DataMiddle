package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 销售发货签收记录实体
 *
 * @author Platform
 * @date 2026-01-26
 */
@Data
@TableName("sales_delivery_receipt")
public class SalesDeliveryReceipt implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 签收单号
     */
    private String receiptNo;

    /**
     * 发货单ID
     */
    private Long deliveryId;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 发货单号
     */
    private String deliveryNo;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 签收方式：1-客户签字 2-电子签收 3-自动签收
     */
    private Integer receiptType;

    /**
     * 签收状态: 1-已签收 2-拒收 3-部分签收
     */
    private Integer receiptStatus;

    /**
     * 签收时间
     */
    private LocalDateTime receiptTime;

    /**
     * 签收人姓名
     */
    @TableField("receiver_name")
    private String receiptPerson;

    /**
     * 签收人电话
     */
    @TableField("receiver_phone")
    private String receiptPhone;

    /**
     * 与收货人关系
     */
    private String receiverRelation;

    /**
     * 签名图片URL
     */
    private String signatureImage;

    /**
     * 签收照片URL
     */
    @TableField("receipt_image")
    private String receiptPhoto;

    /**
     * 签收备注
     */
    private String receiptRemark;

    /**
     * 是否有异常
     */
    private Boolean hasException;

    /**
     * 异常类型
     */
    private String exceptionType;

    /**
     * 异常描述
     */
    private String exceptionDesc;

    /**
     * GPS位置
     */
    private String gpsLocation;

    /**
     * 法人主体ID
     */
    private Long legalEntityId;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
