package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 退款审核请求
 *
 * @author platform
 * @since 2026-02-08
 */
@Data
@Schema(description = "退款审核请求")
public class RefundAuditRequest {

    @NotNull(message = "退款ID不能为空")
    @Schema(description = "退款ID")
    private Long refundId;

    @NotNull(message = "审核结果不能为空")
    @Schema(description = "审核结果(1-通过,2-拒绝)")
    private Integer auditResult;

    @Schema(description = "拒绝原因")
    private String rejectReason;
}
