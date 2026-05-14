package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Member Sign-in Record Entity
 * Table: tb_member_sign
 */
@Data
@TableName("tb_member_sign")
public class MallMemberSign implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Primary Key ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** Group Code */
    @TableField("sJTBM")
    private String groupCode;

    /** Member ID */
    @TableField("iMemberId")
    private Long memberId;

    /** Member Name */
    @TableField("sMemberName")
    private String memberName;

    /** Sign Date */
    @TableField("dSignDate")
    private LocalDate signDate;

    /** Continuous Days */
    @TableField("iContinuousDays")
    private Integer continuousDays;

    /** Points Reward */
    @TableField("iPointsReward")
    private Integer pointsReward;

    /** Remark */
    @TableField("sBZ")
    private String remark;

    /** Create Time */
    @TableField(value = "dCJSJ", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
