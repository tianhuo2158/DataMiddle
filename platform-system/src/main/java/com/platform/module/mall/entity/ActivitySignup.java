package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 活动报名记录表
 * 用于记录用户参与 SIGNUP 类型活动的报名信息、状态及签到情况
 */
@Data
@TableName("mall_activity_signup")
public class ActivitySignup {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 活动ID */
    private Long activityId;

    /** 活动名称（冗余） */
    private String activityName;

    /** 用户ID */
    private Long userId;

    /**
     * 报名状态：
     * REGISTERED - 已报名（积分支付/免费）
     * PAID        - 已付款（现金支付）
     * CHECKED_IN  - 已签到
     * ABSENT      - 未到场
     * REFUNDED    - 已退款/退积分
     * CANCELLED   - 已取消
     */
    private String signupStatus;

    /**
     * 支付方式：POINTS-积分 FEE-现金 FREE-免费
     */
    private String payType;

    /** 消耗积分数 */
    private Integer signupPoints;

    /** 现金报名费 */
    private BigDecimal signupFee;

    /** 实际退款金额（退款时填写） */
    private BigDecimal actualRefund;

    /** 签到码（活动开始前生成，用于到场核验） */
    private String checkinCode;

    /** 签到时间 */
    private LocalDateTime checkinTime;

    /** 关联订单号（现金支付时生成） */
    private String orderNo;

    /** 备注 */
    private String note;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
