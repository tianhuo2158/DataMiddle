package com.platform.module.purchase.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 采购审批记录实体类
 *
 * @author Platform
 * @date 2026-02-05
 */
@Data
@TableName("purchase_approval")
public class PurchaseApproval implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 申请单ID
     */
    private Long requisitionId;

    /**
     * 申请单号
     */
    private String requisitionNo;

    /**
     * 审批级别: 1-一级 2-二级 3-三级
     */
    private Integer approvalLevel;

    /**
     * 审批人
     */
    private String approver;

    /**
     * 审批状态: PENDING-待审批 APPROVED-已批准 REJECTED-已拒绝
     */
    private String approvalStatus;

    /**
     * 审批时间
     */
    private LocalDateTime approvalTime;

    /**
     * 审批意见
     */
    private String approvalComment;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
