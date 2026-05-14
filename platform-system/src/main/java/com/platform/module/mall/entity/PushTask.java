package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * C4 定向推送任务
 */
@Data
@TableName("push_task")
public class PushTask implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 任务编号 PT-yyyyMMdd-xxx */
    private String taskNo;

    /** 任务名称 */
    private String taskName;

    /** 任务类型: COUPON 定向发券, POINTS 积分赠送 */
    private String taskType;

    /** 目标分群ID (NULL=全体会员) */
    private Long segmentId;

    /** 分群名称（冗余） */
    private String segmentName;

    /** 关联优惠券模板ID */
    private Long couponId;

    /** 优惠券名称（冗余） */
    private String couponName;

    /** 积分赠送数量（taskType=POINTS时有效） */
    private Integer pointsAmount;

    /** 目标人数（计划） */
    private Integer targetCount;

    /** 已发送人数 */
    private Integer sentCount;

    /** 成功人数 */
    private Integer successCount;

    /** 失败人数 */
    private Integer failCount;

    /**
     * 状态: DRAFT草稿 PENDING待执行 RUNNING执行中 DONE完成 FAILED失败 CANCELLED已取消
     */
    private String status;

    /** 执行方式: IMMEDIATE立即 SCHEDULED定时 */
    private String scheduleType;

    /** 定时执行时间 */
    private LocalDateTime scheduledTime;

    /** 实际开始时间 */
    private LocalDateTime startTime;

    /** 实际结束时间 */
    private LocalDateTime endTime;

    /** 错误信息 */
    private String errorMsg;

    /** 备注 */
    private String remark;

    /** 创建人 */
    private String createBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
