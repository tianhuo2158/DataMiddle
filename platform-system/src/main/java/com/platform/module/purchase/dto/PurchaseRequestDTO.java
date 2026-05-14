package com.platform.module.purchase.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购申请单DTO
 */
@Data
public class PurchaseRequestDTO {
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 申请单号
     */
    private String requestNo;
    
    /**
     * 申请日期
     */
    private LocalDateTime requestDate;
    
    /**
     * 申请部门
     */
    private String requestDept;
    
    /**
     * 申请人
     */
    private String requestPerson;
    
    /**
     * 申请原因
     */
    private String requestReason;
    
    /**
     * 申请总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 申请状态
     */
    private Integer requestStatus;
    
    /**
     * 审批人
     */
    private String approver;
    
    /**
     * 审批时间
     */
    private LocalDateTime approveTime;
    
    /**
     * 审批备注
     */
    private String approveRemark;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 法人主体ID
     */
    private Long legalEntityId;
    
    /**
     * 申请明细列表
     */
    private List<PurchaseRequestItemDTO> items;
}
