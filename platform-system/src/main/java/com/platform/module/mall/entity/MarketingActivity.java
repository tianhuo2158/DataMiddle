package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 营销活动主表
 */
@Data
@TableName("mall_marketing_activity")
public class MarketingActivity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 活动编号 */
    private String activityNo;

    /** 活动名称 */
    private String activityName;

    /** 活动类型：SECKILL-秒杀 GROUP-拼团 DISCOUNT-折扣 FULLREDUCE-满减 FULLGIFT-满赠 COUPON-优惠券活动 */
    private String activityType;

    /** 活动描述 */
    private String description;

    /** 活动封面图 */
    private String coverImage;

    /** 开始时间 */
    private LocalDateTime startTime;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 活动状态：DRAFT-草稿 ACTIVE-进行中 PAUSED-已暂停 ENDED-已结束 */
    private String status;

    /** 是否全场活动：0-指定商品 1-全场 */
    private Integer isGlobal;

    /** 优先级（数值越大越优先） */
    private Integer priority;

    /** 每人限购次数（0=不限） */
    private Integer limitPerUser;

    /** 活动预算（0=不限） */
    private BigDecimal budget;

    /** 已消耗预算 */
    private BigDecimal usedBudget;

    /** 参与次数统计 */
    private Integer participantCount;

    /** 备注（也用于记录活动地点） */
    private String remark;

    // ==================== 报名相关字段（activityType=SIGNUP时有效） ====================

    /** 是否需要报名：0-不需要 1-需要 */
    private Integer requireSignup;

    /** 报名所需积分（0=不需要积分） */
    private Integer signupPoints;

    /** 报名费（元，0=免费） */
    private BigDecimal signupFee;

    /** 活动地点 */
    private String location;

    /** 活动标签（前端展示徽章，如：进行中/限时/新品/报名中） */
    private String badge;

    /** 活动有效时段（每天精确生效时间段，格式：HH:mm-HH:mm，如 18:00-19:00，为空表示全天有效） */
    private String activeTimeSlot;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @TableLogic
    private Integer isDeleted;
}
