package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Member Points Entity
 * 
 * @author Platform
 * @date 2026-02-09
 */
@Data
@TableName("member_points")
public class MemberPoints implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * User ID
     */
    private Long userId;
    
    /**
     * Total Accumulated Points
     */
    private Integer totalPoints;
    
    /**
     * Available Points
     */
    private Integer availablePoints;
    
    /**
     * Frozen Points
     */
    private Integer frozenPoints;
    
    /**
     * Used Points
     */
    private Integer usedPoints;
    
    /**
     * Expired Points
     */
    private Integer expiredPoints;
    
    /**
     * Current Level Code
     */
    private String levelCode;
    
    /**
     * Points Needed for Next Level
     */
    private Integer upgradePoints;
    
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
