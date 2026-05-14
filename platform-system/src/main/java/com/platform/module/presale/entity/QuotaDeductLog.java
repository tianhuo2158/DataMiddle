package com.platform.module.presale.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 虚拟仓配额扣减流水
 */
@Data
@TableName("tb_quota_deduct_log")
public class QuotaDeductLog {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 虚拟仓ID */
    private Long warehouseId;
    /** 商品ID */
    private Long productId;
    /** 活动ID */
    private Long activityId;

    /**
     * 操作类型：DEDUCT=扣减, RELEASE=释放, CONFIRM=确认消费, ADD=追加, INIT=初始化, RECONCILE=对账修正
     */
    private String opType;

    /** 操作数量（正数=增加配额，负数=扣减配额） */
    private Integer changeQty;
    /** 操作前可用配额（来自DB） */
    private Integer beforeQty;
    /** 操作后可用配额（来自DB） */
    private Integer afterQty;

    /** 关联业务单号（预售订单号等） */
    private String bizOrderNo;
    /** 操作人 */
    private String operator;
    /** 备注 */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
