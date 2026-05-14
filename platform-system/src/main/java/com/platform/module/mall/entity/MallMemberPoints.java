package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 会员积分明细实体类
 */
@Data
@TableName("mall_points")
public class MallMemberPoints {
    
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 会员ID（用户ID）
     */
    private Long userId;
    
    /**
     * 微信OpenID
     */
    private String openid;
    
    // ==================== 积分信息 ====================
    
    /**
     * 积分类型: 1-获得 2-使用 3-过期 4-退回
     */
    private Integer type;
    
    /**
     * 积分数(正数为增加,负数为减少)
     */
    private Integer points;
    
    /**
     * 变动前积分
     */
    private Integer balanceBefore;
    
    /**
     * 变动后积分
     */
    private Integer balanceAfter;
    
    // ==================== 来源信息 ====================
    
    /**
     * 来源类型: ORDER-订单 SIGN-签到 ACTIVITY-活动 EXCHANGE-兑换 MANUAL-手动调整
     */
    private String sourceType;
    
    /**
     * 来源ID(订单ID等)
     */
    private Long sourceId;
    
    /**
     * 来源单号
     */
    private String sourceNo;
    
    /**
     * 备注/原因
     */
    private String reason;
    
    // ==================== 审计字段 ====================
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
