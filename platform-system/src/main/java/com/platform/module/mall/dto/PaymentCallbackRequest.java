package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 支付回调请求
 *
 * @author platform
 * @since 2026-02-08
 */
@Data
@Schema(description = "支付回调请求")
public class PaymentCallbackRequest {

    @NotBlank(message = "订单编号不能为空")
    @Schema(description = "订单编号")
    private String orderNo;

    @NotBlank(message = "第三方交易号不能为空")
    @Schema(description = "第三方交易号")
    private String transactionId;

    @NotNull(message = "支付状态不能为空")
    @Schema(description = "支付状态(1-支付成功,2-支付失败)")
    private Integer payStatus;

    @Schema(description = "回调内容")
    private String callbackContent;
}
