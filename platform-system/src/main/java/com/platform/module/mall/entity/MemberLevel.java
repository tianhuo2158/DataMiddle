package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Member Level Entity
 * 
 * @author Platform
 * @date 2026-02-09
 */
@Data
@TableName("member_level")
public class MemberLevel implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * Level Code: NORMAL, SILVER, GOLD, DIAMOND
     */
    private String levelCode;
    
    /**
     * Level Name
     */
    private String levelName;
    
    /**
     * Minimum Points Requirement
     */
    private Integer minPoints;
    
    /**
     * Maximum Points (NULL = No Limit)
     */
    private Integer maxPoints;
    
    /**
     * Discount Rate: 0.95 = 5% Off
     */
    private BigDecimal discountRate;
    
    /**
     * Points Multiplier: 1.5 = 1.5x Points
     */
    private BigDecimal pointsRatio;
    
    /**
     * Free Shipping: 1=Yes, 0=No
     */
    private Integer freeShipping;
    
    /**
     * Birthday Bonus Points
     */
    private Integer birthdayBonus;
    
    /**
     * Level Icon URL
     */
    private String levelIcon;
    
    /**
     * Level Description
     */
    private String levelDesc;
    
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
