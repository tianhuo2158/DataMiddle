package com.platform.module.presale.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 预售订单状态变更日志 —— 全链路状态机审计
 */
@Data
@TableName("presale_order_state_log")
public class PresaleOrderStateLog {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 预售订单ID */
    private Long orderId;
    /** 预售订单号 */
    private String presaleOrderNo;

    /** 变更前状态 */
    private String fromStatus;
    /** 变更后状态 */
    private String toStatus;
    /** 触发动作（事件类型） */
    private String action;
    /** 操作人ID（0=系统自动） */
    private Long operatorId;
    /** 操作人类型：USER/OPERATOR/SYSTEM */
    private String operatorType;
    /** 备注/原因 */
    private String remark;
    /** 扩展信息（JSON） */
    private String extraInfo;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
