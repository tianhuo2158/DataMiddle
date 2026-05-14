package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 创建支付请求
 *
 * @author platform
 * @since 2026-02-08
 */
@Data
@Schema(description = "创建支付请求")
public class PaymentCreateRequest {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID")
    private Long orderId;

    @NotBlank(message = "订单编号不能为空")
    @Schema(description = "订单编号")
    private String orderNo;

    @NotBlank(message = "支付方式不能为空")
    @Schema(description = "支付方式(WX_PAY,ALI_PAY)")
    private String payType;

    @NotNull(message = "支付金额不能为空")
    @Schema(description = "支付金额")
    private BigDecimal payAmount;
}
