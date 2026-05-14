package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * POS门店订单（线下收银记录）
 */
@Data
@TableName("pos_order")
public class PosOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * POS订单号（由POS系统生成）
     */
    private String posOrderNo;

    /**
     * 平台订单号（接入后生成）
     */
    private String platformOrderNo;

    /**
     * 会员ID（识别后填入，未识别则为null）
     */
    private Long memberId;

    /**
     * 门店ID
     */
    private Long storeId;

    /**
     * 门店名称
     */
    private String storeName;

    /**
     * 收银员ID
     */
    private String cashierId;

    /**
     * 原始金额
     */
    private BigDecimal originalAmount;

    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 实付金额
     */
    private BigDecimal payAmount;

    /**
     * 支付方式：CASH/WECHAT/ALIPAY/CARD/MIXED
     */
    private String payMethod;

    /**
     * 使用的优惠券核销码
     */
    private String couponCode;

    /**
     * 本单获得积分
     */
    private Integer earnedPoints;

    /**
     * 状态：PAID-已支付 REFUNDED-已退款 CANCELLED-已取消
     */
    private String status;

    /**
     * 消费时间（POS系统记录的时间）
     */
    private LocalDateTime consumeTime;

    /**
     * 商品明细JSON
     */
    private String itemsJson;

    /**
     * 原始请求JSON（留存备查）
     */
    private String rawRequest;

    /**
     * 积分是否已结算：1-是 0-否
     */
    private Integer pointsSettled;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
