package com.platform.module.tms.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * TMS配送订单主表
 *
 * @author platform
 * @since 2026-01-12
 */
@Data
@TableName("tms_delivery_order")
public class TmsDeliveryOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 配送单号 */
    private String deliveryNo;

    /** 关联OMS订单号 */
    private String omsOrderNo;

    /** 来源平台(DOUYIN/MEITUAN/JD/PDD/TAOBAO/MANUAL) */
    private String sourcePlatform;

    /** 物流公司编码(SF/YTO/STO/ZTO/YD/JD/BEST/EMS) */
    private String carrierCode;

    /** 物流公司名称 */
    private String carrierName;

    /** 运单号 */
    private String waybillNo;

    // ==================== 发货信息 ====================

    /** 发货仓库ID */
    private Long warehouseId;

    /** 发货人 */
    private String senderName;

    /** 发货电话 */
    private String senderPhone;

    /** 发货省份 */
    private String senderProvince;

    /** 发货城市 */
    private String senderCity;

    /** 发货区域 */
    private String senderDistrict;

    /** 发货详细地址 */
    private String senderAddress;

    // ==================== 收货信息 ====================

    /** 收货人 */
    private String receiverName;

    /** 收货电话 */
    private String receiverPhone;

    /** 收货省份 */
    private String receiverProvince;

    /** 收货城市 */
    private String receiverCity;

    /** 收货区域 */
    private String receiverDistrict;

    /** 收货详细地址 */
    private String receiverAddress;

    // ==================== 包裹信息 ====================

    /** 包裹重量(kg) */
    private BigDecimal weight;

    /** 包裹长度(cm) */
    private BigDecimal length;

    /** 包裹宽度(cm) */
    private BigDecimal width;

    /** 包裹高度(cm) */
    private BigDecimal height;

    /** 商品数量 */
    private Integer goodsCount;

    /** 商品描述 */
    private String goodsDesc;

    /** 货物价值(元) */
    private BigDecimal goodsValue;

    // ==================== 费用信息 ====================

    /** 运费(元) */
    private BigDecimal freight;

    /** 保价费(元) */
    private BigDecimal insuranceFee;

    /** 是否到付 */
    private Boolean collectOnDelivery;

    // ==================== 状态信息 ====================

    /**
     * 配送状态
     * 0-待揽收 1-已揽收 2-运输中 3-派送中 4-已签收 5-异常 6-已取消
     */
    private Integer status;

    /** 预计到货时间 */
    private LocalDateTime expectedDeliveryTime;

    /** 实际发货时间 */
    private LocalDateTime actualShipTime;

    /** 实际签收时间 */
    private LocalDateTime actualDeliveryTime;

    /** 签收人 */
    private String signedBy;

    /** 备注 */
    private String remark;

    /** 异常原因 */
    private String exceptionReason;

    // ==================== 审计字段 ====================

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private String createBy;

    private String updateBy;
}
