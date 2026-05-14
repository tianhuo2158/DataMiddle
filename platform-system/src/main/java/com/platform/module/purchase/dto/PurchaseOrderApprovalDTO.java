package com.platform.module.purchase.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 采购订单审批DTO
 */
@Data
public class PurchaseOrderApprovalDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long orderId;             // 订单ID
    private String approvalStatus;    // 审批状态：APPROVED/REJECTED
    private String approvalComment;   // 审批意见
    private String approver;          // 审批人
}
