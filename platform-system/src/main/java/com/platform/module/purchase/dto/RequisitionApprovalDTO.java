package com.platform.module.purchase.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

/**
 * 采购审批DTO
 *
 * @author Platform
 * @date 2026-02-05
 */
@Data
public class RequisitionApprovalDTO {

    /**
     * 申请单ID
     */
    @NotNull(message = "申请单ID不能为空")
    private Long requisitionId;

    /**
     * 审批状态: APPROVED-已批准 REJECTED-已拒绝
     */
    @NotBlank(message = "审批状态不能为空")
    private String approvalStatus;

    /**
     * 审批意见
     */
    private String approvalComment;

    /**
     * 审批人
     */
    private String approver;
}
