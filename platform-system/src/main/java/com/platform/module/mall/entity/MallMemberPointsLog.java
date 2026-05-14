package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Member Points Log Entity
 * Table: tb_member_points_log
 */
@Data
@TableName("tb_member_points_log")
public class MallMemberPointsLog implements Serializable {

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

    /** Related Order No */
    @TableField("sOrderNo")
    private String orderNo;

    /** Points Change: Positive=Add, Negative=Deduct */
    @TableField("iPointsChange")
    private Integer pointsChange;

    /** Points Before */
    @TableField("iPointsBefore")
    private Integer pointsBefore;

    /** Points After */
    @TableField("iPointsAfter")
    private Integer pointsAfter;

    /** Change Type: ORDER,SIGN,EXCHANGE,EXPIRE,MANUAL,REFUND */
    @TableField("sChangeType")
    private String changeType;

    /** Change Reason */
    @TableField("sChangeReason")
    private String changeReason;

    /** Expire Date */
    @TableField("dExpireDate")
    private LocalDate expireDate;

    /** Operator ID */
    @TableField("iOperatorId")
    private Long operatorId;

    /** Operator Name */
    @TableField("sOperatorName")
    private String operatorName;

    /** Remark */
    @TableField("sBZ")
    private String remark;

    /** Create Time */
    @TableField(value = "dCJSJ", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
