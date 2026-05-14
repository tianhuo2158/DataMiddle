package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * C4 推送明细记录
 */
@Data
@TableName("push_record")
public class PushRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 关联任务ID */
    private Long taskId;

    /** 任务编号（冗余） */
    private String taskNo;

    /** 会员ID */
    private Long memberId;

    /** 会员姓名（冗余） */
    private String memberName;

    /** 手机号（冗余） */
    private String memberPhone;

    /** 任务类型 */
    private String taskType;

    /** 优惠券模板ID */
    private Long couponId;

    /** 领取记录编号 */
    private String receiveCode;

    /** 积分数量 */
    private Integer pointsAmount;

    /**
     * 状态: PENDING待处理 SUCCESS成功 FAIL失败 SKIP跳过
     */
    private String status;

    /** 失败原因 */
    private String failReason;

    /** 处理时间 */
    private LocalDateTime processTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
