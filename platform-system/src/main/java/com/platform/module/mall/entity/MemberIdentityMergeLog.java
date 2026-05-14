package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 会员身份合并日志
 */
@Data
@TableName("member_identity_merge_log")
public class MemberIdentityMergeLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 源会员ID（被合并的）
     */
    private Long sourceMemberId;

    /**
     * 目标会员ID（保留的）
     */
    private Long targetMemberId;

    /**
     * 合并原因：PHONE_MATCH/UNIONID_MATCH/MANUAL/CARD_MATCH
     */
    private String mergeReason;

    /**
     * 操作人（为空表示系统自动合并）
     */
    private String operator;

    /**
     * 合并时合并的标识数量
     */
    private Integer mergedIdentityCount;

    /**
     * 备注
     */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
