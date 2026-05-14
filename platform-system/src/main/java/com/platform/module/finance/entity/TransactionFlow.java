package com.platform.module.finance.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 统一交易流水实体类
 *
 * @author platform
 * @since 2026-03-27
 */
@Data
@TableName("tb_transaction_flow")
@Schema(description = "统一交易流水")
public class TransactionFlow implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "流水号（系统唯一）")
    private String flowNo;

    @Schema(description = "来源类型: MALL/SALES/OMS/PRESALE/POS")
    private String sourceType;

    @Schema(description = "来源订单号")
    private String sourceOrderNo;

    @Schema(description = "来源订单主键ID")
    private Long sourceId;

    @Schema(description = "用户ID（B2C使用）")
    private Long userId;

    @Schema(description = "客户ID（B2B使用）")
    private Long customerId;

    @Schema(description = "客户/用户名称")
    private String customerName;

    @Schema(description = "主商品ID")
    private Long productId;

    @Schema(description = "商品名称/订单描述")
    private String productName;

    @Schema(description = "订单总额")
    private BigDecimal grossAmount;

    @Schema(description = "折扣优惠")
    private BigDecimal discountAmount;

    @Schema(description = "优惠券抵扣")
    private BigDecimal couponAmount;

    @Schema(description = "运费")
    private BigDecimal freightAmount;

    @Schema(description = "实收金额")
    private BigDecimal netAmount;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "渠道: 天猫/京东/小程序/POS/B2B/线下")
    private String channel;

    @Schema(description = "状态: PAID/PENDING/REFUNDED/CANCELLED")
    private String status;

    @Schema(description = "支付方式: ALIPAY/WECHAT/BANK/CASH")
    private String paymentMethod;

    @Schema(description = "交易发生时间")
    private LocalDateTime flowTime;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "法人主体名称")
    private String legalEntityName;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Schema(description = "删除标志 0未删除 1已删除")
    @TableLogic
    private Integer isDeleted;
}
