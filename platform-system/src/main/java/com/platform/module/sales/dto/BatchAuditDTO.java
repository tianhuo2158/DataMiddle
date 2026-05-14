package com.platform.module.sales.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 批量审核DTO
 *
 * @author platform
 * @since 2026-01-21
 */
@Data
@Schema(description = "批量审核请求")
public class BatchAuditDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "订单ID列表不能为空")
    @Schema(description = "订单ID列表", required = true)
    private List<Long> orderIds;

    @NotNull(message = "审核状态不能为空")
    @Schema(description = "审核状态: 1-审核通过 2-审核拒绝", required = true)
    private Integer auditStatus;

    @Schema(description = "审核备注")
    private String auditRemark;
}
