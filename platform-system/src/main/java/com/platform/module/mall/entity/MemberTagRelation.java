package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 会员-标签关联表（会员打标记录）
 */
@Data
@TableName("member_tag_relation")
public class MemberTagRelation {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 会员ID
     */
    private Long memberId;

    /**
     * 标签编码
     */
    private String tagCode;

    /**
     * 标签值（对于RFM等分层标签，记录具体值，如：VIP/GROWTH/SLEEP）
     */
    private String tagValue;

    /**
     * 来源：AUTO-系统自动 MANUAL-运营手动
     */
    private String source;

    /**
     * 操作人（手动打标时填写）
     */
    private String operator;

    /**
     * 过期时间（为空表示永久有效）
     */
    private LocalDateTime expireTime;

    /**
     * 备注
     */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
