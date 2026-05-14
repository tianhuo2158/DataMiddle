package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 分群会员快照（每次刷新后存储分群结果）
 */
@Data
@TableName("member_segment_result")
public class MemberSegmentResult {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 分群ID
     */
    private Long segmentId;

    /**
     * 会员ID
     */
    private Long memberId;

    /**
     * 加入分群时间
     */
    private LocalDateTime joinTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
