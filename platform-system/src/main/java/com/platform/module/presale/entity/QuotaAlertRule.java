package com.platform.module.presale.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 虚拟仓配额预警规则
 * 当可用配额低于阈值时，系统自动触发告警通知
 */
@Data
@TableName("quota_alert_rule")
public class QuotaAlertRule {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 虚拟仓ID */
    private Long warehouseId;

    /** 活动ID（NULL表示对该仓所有活动生效） */
    private Long activityId;

    /** 商品ID（NULL表示对活动所有商品生效） */
    private Long productId;

    /** 告警类型：PERCENT=百分比, ABSOLUTE=绝对值 */
    private String alertType;

    /** 告警阈值（PERCENT时表示剩余百分比，如10=10%; ABSOLUTE时表示剩余绝对数量） */
    private Integer alertThreshold;

    /** 告警级别：WARN=警告, CRITICAL=严重, EMERGENCY=紧急 */
    private String alertLevel;

    /** 是否启用：1-是 0-否 */
    private Integer isEnabled;

    /** 上次触发时间 */
    private LocalDateTime lastTriggeredAt;

    /** 告警接收人（逗号分隔，如邮箱/手机/钉钉ID） */
    private String notifyTargets;

    /** 冷却时间（秒），同一规则重复触发的最小间隔，防止告警风暴 */
    private Integer cooldownSeconds;

    /** 备注 */
    private String remark;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
