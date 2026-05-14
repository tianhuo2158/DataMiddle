package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 售后审核请求
 *
 * @author platform
 * @since 2026-02-08
 */
@Data
@Schema(description = "售后审核请求")
public class AfterSaleAuditRequest {

    @NotNull(message = "售后ID不能为空")
    @Schema(description = "售后ID")
    private Long afterSaleId;

    @NotNull(message = "审核结果不能为空")
    @Schema(description = "审核结果(1-通过,2-拒绝)")
    private Integer auditResult;

    @Schema(description = "拒绝原因")
    private String rejectReason;
}
