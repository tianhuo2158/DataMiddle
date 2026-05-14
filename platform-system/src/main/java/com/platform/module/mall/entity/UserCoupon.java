package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * User Coupon Entity
 * 
 * @author Platform
 * @date 2026-02-09
 */
@Data
@TableName("user_coupon")
public class UserCoupon implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * User ID
     */
    private Long userId;
    
    /**
     * Coupon Template ID
     */
    private Long templateId;
    
    /**
     * Coupon Code
     */
    private String couponCode;
    
    /**
     * Coupon Name
     */
    private String couponName;
    
    /**
     * Coupon Type
     */
    private String couponType;
    
    /**
     * Discount Amount
     */
    private BigDecimal discountAmount;
    
    /**
     * Discount Rate
     */
    private BigDecimal discountRate;
    
    /**
     * Minimum Purchase Amount
     */
    private BigDecimal minAmount;
    
    /**
     * Maximum Discount
     */
    private BigDecimal maxDiscount;
    
    /**
     * Receive Source: MANUAL, SIGN_IN, ORDER, EXCHANGE, GIFT
     */
    private String receiveSource;
    
    /**
     * Receive Time
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime receiveTime;
    
    /**
     * Valid From
     */
    private LocalDateTime startTime;
    
    /**
     * Valid Until
     */
    private LocalDateTime endTime;
    
    /**
     * Use Status: 0=Unused, 1=Used, 2=Expired
     */
    private Integer useStatus;
    
    /**
     * Use Time
     */
    private LocalDateTime useTime;
    
    /**
     * Order ID (When Used)
     */
    private Long orderId;
    
    /**
     * Remark
     */
    private String remark;
    
    /**
     * Create Time
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
