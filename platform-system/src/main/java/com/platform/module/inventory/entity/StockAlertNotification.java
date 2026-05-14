package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 库存预警通知实体
 *
 * @author platform
 * @since 2026-02-12
 */
@Data
@TableName("stock_alert_notification")
public class StockAlertNotification {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 预警日志ID
     */
    private Long alertLogId;

    /**
     * 预警规则ID
     */
    private Long ruleId;

    /**
     * 通知渠道（EMAIL/SMS/SYSTEM）
     */
    private String notifyChannel;

    /**
     * 接收人ID
     */
    private Long receiverId;

    /**
     * 接收人姓名（冗余）
     */
    private String receiverName;

    /**
     * 接收地址（邮箱/手机号/用户ID）
     */
    private String receiverAddress;

    /**
     * 通知主题
     */
    private String notifyTitle;

    /**
     * 通知内容
     */
    private String notifyContent;

    /**
     * 发送状态（PENDING/SENDING/SUCCESS/FAILED）
     */
    private String sendStatus;

    /**
     * 发送时间
     */
    private LocalDateTime sendTime;

    /**
     * 发送失败原因
     */
    private String failReason;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 读取状态（0-未读 1-已读）
     */
    private Integer readStatus;

    /**
     * 读取时间
     */
    private LocalDateTime readTime;

    /**
     * 优先级（URGENT/HIGH/NORMAL/LOW）
     */
    private String priority;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 是否已归档（0-否 1-是）
     */
    private Integer archived;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
