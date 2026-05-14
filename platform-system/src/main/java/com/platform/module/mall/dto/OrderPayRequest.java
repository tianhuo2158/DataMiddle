package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单支付请求
 *
 * @author platform
 * @since 2026-01-18
 */
@Data
@Schema(description = "订单支付请求")
public class OrderPayRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "订单ID", required = true)
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @Schema(description = "支付方式", example = "WECHAT_PAY", required = true, 
            allowableValues = {"WECHAT_PAY", "ALIPAY", "BALANCE"})
    @NotBlank(message = "支付方式不能为空")
    private String paymentMethod;

    @Schema(description = "微信支付码（微信支付时必填）")
    private String wxPayCode;
}
