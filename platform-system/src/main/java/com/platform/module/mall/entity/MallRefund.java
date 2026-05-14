package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款申请实体类
 *
 * @author platform
 * @since 2026-02-07
 */
@Data
@TableName("mall_refund")
@Schema(description = "退款申请")
public class MallRefund implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "退款ID")
    private Long id;

    @Schema(description = "集团编码")
    private String groupCode;

    @Schema(description = "退款单号")
    private String refundNo;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单编号")
    private String orderNo;

    @TableField("member_id")
    @Schema(description = "会员ID")
    private Long userId;

    @Schema(description = "退款类型(1-仅退款,2-退货退款)")
    private Integer refundType;

    @Schema(description = "退款原因")
    private String refundReason;

    @Schema(description = "退款金额")
    private BigDecimal refundAmount;

    @Schema(description = "退款状态(0-待审核,1-审核通过,2-审核拒绝,3-退款中,4-退款成功,5-退款失败)")
    private Integer refundStatus;

    @Schema(description = "退款说明")
    private String refundDesc;

    @Schema(description = "凭证图片(逗号分隔)")
    private String proofImages;

    @Schema(description = "拒绝原因")
    private String rejectReason;

    @Schema(description = "退款完成时间")
    private LocalDateTime refundTime;

    @Schema(description = "备注")
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
