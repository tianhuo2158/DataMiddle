package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Coupon Template Entity
 * 
 * @author Platform
 * @date 2026-02-09
 */
@Data
@TableName("coupon_template")
public class CouponTemplate implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * Coupon Code
     */
    private String couponCode;
    
    /**
     * Coupon Name
     */
    private String couponName;
    
    /**
     * Type: FULL_REDUCTION, DISCOUNT, EXCHANGE
     */
    private String couponType;
    
    /**
     * Discount Amount (Full Reduction)
     */
    private BigDecimal discountAmount;
    
    /**
     * Discount Rate: 0.9 = 10% Off
     */
    private BigDecimal discountRate;
    
    /**
     * Minimum Purchase Amount
     */
    private BigDecimal minAmount;
    
    /**
     * Maximum Discount Amount
     */
    private BigDecimal maxDiscount;
    
    /**
     * Total Quantity (0 = Unlimited)
     */
    private Integer totalQuantity;
    
    /**
     * Received Quantity
     */
    private Integer receivedQuantity;
    
    /**
     * Used Quantity
     */
    private Integer usedQuantity;
    
    /**
     * Per User Limit
     */
    private Integer perUserLimit;
    
    /**
     * Valid Days
     */
    private Integer validDays;
    
    /**
     * Start Time
     */
    private LocalDateTime startTime;
    
    /**
     * End Time
     */
    private LocalDateTime endTime;
    
    /**
     * Product Scope: ALL, CATEGORY, PRODUCT
     */
    private String productScope;
    
    /**
     * Product IDs (Comma Separated)
     */
    private String productIds;
    
    /**
     * Category IDs (Comma Separated)
     */
    private String categoryIds;
    
    /**
     * Member Level Limit (Comma Separated)
     */
    private String levelLimit;
    
    /**
     * Exchange Points (0 = Not Exchangeable)
     */
    private Integer exchangePoints;
    
    /**
     * Usage Instructions
     */
    private String description;
    
    /**
     * Status: 1=Active, 0=Inactive
     */
    private Integer status;
    
    /**
     * Create Time
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * Update Time
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
