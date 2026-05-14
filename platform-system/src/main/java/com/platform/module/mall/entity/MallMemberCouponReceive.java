package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Member Coupon Receive Record Entity
 * Table: tb_member_coupon_receive
 */
@Data
@TableName("tb_member_coupon_receive")
public class MallMemberCouponReceive implements Serializable {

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

    /** Coupon ID */
    @TableField("iCouponId")
    private Long couponId;

    /** Coupon Code */
    @TableField("sCouponCode")
    private String couponCode;

    /** Coupon Name */
    @TableField("sCouponName")
    private String couponName;

    /** Receive Code (Unique) */
    @TableField("sReceiveCode")
    private String receiveCode;

    /** Receive Source: MANUAL,AUTO,ACTIVITY */
    @TableField("sReceiveSource")
    private String receiveSource;

    /** Receive Date */
    @TableField("dReceiveDate")
    private LocalDateTime receiveDate;

    /** Valid Start Date */
    @TableField("dValidStartDate")
    private LocalDateTime validStartDate;

    /** Valid End Date */
    @TableField("dValidEndDate")
    private LocalDateTime validEndDate;

    /** Status: 1=Unused,2=Used,3=Expired,4=Voided */
    @TableField("iStatus")
    private Integer status;

    /** Order No (when used) */
    @TableField("sOrderNo")
    private String orderNo;

    /** Use Date */
    @TableField("dUseDate")
    private LocalDateTime useDate;

    /** Remark */
    @TableField("sBZ")
    private String remark;

    /** Create Time */
    @TableField(value = "dCJSJ", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** Update Time */
    @TableField(value = "dXGSJ", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
