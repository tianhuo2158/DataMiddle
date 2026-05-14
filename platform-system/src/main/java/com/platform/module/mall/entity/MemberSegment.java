package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 会员分群定义表
 */
@Data
@TableName("member_segment")
public class MemberSegment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 分群名称（如：2026古尔邦节高意向客群）
     */
    private String segmentName;

    /**
     * 分群描述
     */
    private String description;

    /**
     * 分群规则JSON（见 SegmentRule 格式）
     * 示例：{"logic":"AND","conditions":[{"field":"rfm_level","operator":"in","value":["VIP","GROWTH"]}]}
     */
    private String rulesJson;

    /**
     * 刷新模式：MANUAL-手动 DAILY-每日自动 REALTIME-实时
     */
    private String refreshMode;

    /**
     * 预估人数（每次刷新后更新）
     */
    private Integer estimatedCount;

    /**
     * 关联动作（如：PRESALE_COUPON_GURBAN_2026）
     */
    private String linkedAction;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 最后刷新时间
     */
    private LocalDateTime lastRefreshTime;

    /**
     * 创建人
     */
    private String createdBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}
