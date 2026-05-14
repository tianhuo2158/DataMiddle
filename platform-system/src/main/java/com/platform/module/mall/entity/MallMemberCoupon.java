package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Member Coupon Template Entity
 * Table: tb_member_coupon
 */
@Data
@TableName("tb_member_coupon")
public class MallMemberCoupon implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Primary Key ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** Group Code */
    @TableField("sJTBM")
    private String groupCode;

    /** Coupon Code */
    @TableField("sCouponCode")
    private String couponCode;

    /** Coupon Name */
    @TableField("sCouponName")
    private String couponName;

    /** Type: FULL_REDUCE,DISCOUNT,FIXED */
    @TableField("sCouponType")
    private String couponType;

    /** Min Amount */
    @TableField("dMinAmount")
    private BigDecimal minAmount;

    /** Discount Amount */
    @TableField("dDiscountAmount")
    private BigDecimal discountAmount;

    /** Discount Rate: 0.8=20% off */
    @TableField("dDiscountRate")
    private BigDecimal discountRate;

    /** Max Discount Amount */
    @TableField("dMaxDiscount")
    private BigDecimal maxDiscount;

    /** Min Level Required: 0=No limit */
    @TableField("iMinLevel")
    private Integer minLevel;

    /** Applicable Products (JSON) */
    @TableField("sApplicableProducts")
    private String applicableProducts;

    /** Applicable Categories (JSON) */
    @TableField("sApplicableCategories")
    private String applicableCategories;

    /** Total Quantity: 0=Unlimited */
    @TableField("iTotalQuantity")
    private Integer totalQuantity;

    /** Received Quantity */
    @TableField("iReceivedQuantity")
    private Integer receivedQuantity;

    /** Used Quantity */
    @TableField("iUsedQuantity")
    private Integer usedQuantity;

    /** Max Per User */
    @TableField("iMaxPerUser")
    private Integer maxPerUser;

    /** Start Date */
    @TableField("dStartDate")
    private LocalDateTime startDate;

    /** End Date */
    @TableField("dEndDate")
    private LocalDateTime endDate;

    /** Valid Days (after receive) */
    @TableField("iValidDays")
    private Integer validDays;

    /** Description */
    @TableField("sDescription")
    private String description;

    /** Status: 1=Enabled,0=Disabled */
    @TableField("iXTSY")
    private Integer status;

    /** Remark */
    @TableField("sBZ")
    private String remark;

    /** Create Time */
    @TableField(value = "dCJSJ", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** Update Time */
    @TableField(value = "dXGSJ", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
