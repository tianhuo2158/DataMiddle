package com.platform.module.analytics.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * D4 配额智能推荐记录
 */
@Data
@TableName("analytics_quota_recommend")
public class AnalyticsQuotaRecommend {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 节日代码，如 GURBAN_2026 */
    private String festivalCode;

    /** 节日名称 */
    private String festivalName;

    /** 关联预售活动名称 */
    private String activityName;

    /** 目标仓库ID */
    private Long warehouseId;

    /** 目标仓库名称（冗余） */
    private String warehouseName;

    /** 当前配额 */
    private Integer currentQuota;

    /** 推荐配额 */
    private Integer recommendedQuota;

    /** 变化量（推荐 - 当前） */
    private Integer delta;

    /** 推荐理由 */
    private String reason;

    /** 置信度 0~1 */
    private BigDecimal confidence;

    /** 状态：PENDING / APPROVED / REJECTED */
    private String status;

    /** 操作人名称 */
    private String operatorName;

    /** 操作备注 */
    private String operatorRemark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
