package com.platform.module.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 交易流水列表VO
 *
 * @author platform
 * @since 2026-03-27
 */
@Data
@Schema(description = "交易流水列表VO")
public class TransactionFlowVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "流水号")
    private String flowNo;

    @Schema(description = "来源类型")
    private String sourceType;

    @Schema(description = "来源类型名称")
    private String sourceTypeName;

    @Schema(description = "来源订单号")
    private String sourceOrderNo;

    @Schema(description = "客户/用户名称")
    private String customerName;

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

    @Schema(description = "渠道")
    private String channel;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "支付方式")
    private String paymentMethod;

    @Schema(description = "支付方式名称")
    private String paymentMethodName;

    @Schema(description = "交易时间")
    private LocalDateTime flowTime;

    @Schema(description = "法人主体名称")
    private String legalEntityName;
}
