package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 售后申请请求
 *
 * @author platform
 * @since 2026-02-08
 */
@Data
@Schema(description = "售后申请请求")
public class AfterSaleApplyRequest {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID")
    private Long orderId;

    @NotNull(message = "服务类型不能为空")
    @Schema(description = "服务类型(1-换货,2-维修,3-补发)")
    private Integer serviceType;

    @NotBlank(message = "服务原因不能为空")
    @Schema(description = "服务原因")
    private String serviceReason;

    @Schema(description = "问题描述")
    private String serviceDesc;

    @Schema(description = "凭证图片")
    private List<String> proofImages;
}
