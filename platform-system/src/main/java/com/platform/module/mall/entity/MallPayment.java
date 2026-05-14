package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付记录实体类
 *
 * @author platform
 * @since 2026-02-07
 */
@Data
@TableName("mall_payment")
@Schema(description = "支付记录")
public class MallPayment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "支付记录ID")
    private Long id;

    @TableField("group_code")
    @Schema(description = "集团编码")
    private String groupCode;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "支付方式(WX_PAY,ALI_PAY)")
    private String payType;

    @Schema(description = "支付金额")
    private BigDecimal payAmount;

    @Schema(description = "支付状态(0-待支付,1-支付成功,2-支付失败,3-已取消)")
    private Integer payStatus;

    @Schema(description = "第三方交易号")
    private String transactionId;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "支付回调内容")
    private String callbackContent;

    @Schema(description = "备注")
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
