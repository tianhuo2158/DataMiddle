package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Points Record Entity
 * 
 * @author Platform
 * @date 2026-02-09
 */
@Data
@TableName("points_record")
public class PointsRecord implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * User ID
     */
    private Long userId;
    
    /**
     * Points Change (Positive=Earn, Negative=Spend)
     */
    private Integer points;
    
    /**
     * Record Type: EARN, SPEND, EXPIRE, REFUND
     */
    private String recordType;
    
    /**
     * Business Type: ORDER, SIGN_IN, SHARE, COMMENT, EXCHANGE, BIRTHDAY
     */
    private String businessType;
    
    /**
     * Related Business ID (Order ID/Product ID)
     */
    private Long businessId;
    
    /**
     * Description
     */
    private String description;
    
    /**
     * Balance Before Change
     */
    private Integer balanceBefore;
    
    /**
     * Balance After Change
     */
    private Integer balanceAfter;
    
    /**
     * Expiration Time
     */
    private LocalDateTime expireTime;
    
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
