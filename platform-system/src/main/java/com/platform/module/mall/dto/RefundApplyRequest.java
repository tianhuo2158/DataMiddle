package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 退款申请请求
 *
 * @author platform
 * @since 2026-02-08
 */
@Data
@Schema(description = "退款申请请求")
public class RefundApplyRequest {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID")
    private Long orderId;

    @NotNull(message = "退款类型不能为空")
    @Schema(description = "退款类型(1-仅退款,2-退货退款)")
    private Integer refundType;

    @NotBlank(message = "退款原因不能为空")
    @Schema(description = "退款原因")
    private String refundReason;

    @NotNull(message = "退款金额不能为空")
    @Schema(description = "退款金额")
    private BigDecimal refundAmount;

    @Schema(description = "退款说明")
    private String refundDesc;

    @Schema(description = "凭证图片")
    private List<String> proofImages;

    @NotEmpty(message = "退款商品不能为空")
    @Schema(description = "退款商品明细ID列表")
    private List<Long> orderItemIds;
}
