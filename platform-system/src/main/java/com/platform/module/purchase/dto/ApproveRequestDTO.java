package com.platform.module.purchase.dto;

import lombok.Data;

/**
 * 采购申请审批DTO
 */
@Data
public class ApproveRequestDTO {
    
    /**
     * 申请单ID
     */
    private Long requestId;
    
    /**
     * 审批结果：1-通过 2-拒绝
     */
    private Integer approveResult;
    
    /**
     * 审批备注
     */
    private String approveRemark;
    
    /**
     * 审批人
     */
    private String approver;
}
