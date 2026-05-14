package com.platform.module.purchase.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购申请实体类
 *
 * @author Platform
 * @date 2026-02-05
 */
@Data
@TableName("purchase_requisition")
public class PurchaseRequisition implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 申请单号
     */
    private String requisitionNo;

    /**
     * 申请日期
     */
    private LocalDate requisitionDate;

    /**
     * 申请人
     */
    private String applicant;

    /**
     * 申请部门
     */
    private String department;

    /**
     * 申请类型: NORMAL-正常采购 URGENT-紧急采购 PLAN-计划采购
     */
    private String requisitionType;

    /**
     * 优先级: 1-最高 2-高 3-中 4-低 5-最低
     */
    private Integer priority;

    /**
     * 需求日期
     */
    private LocalDate requiredDate;

    /**
     * 申请总金额
     */
    private BigDecimal totalAmount;

    /**
     * 状态: 1-草稿 2-待审批 3-审批中 4-已批准 5-已拒绝 6-已取消 7-已转订单
     */
    private Integer status;

    /**
     * 审批状态: PENDING-待审批 APPROVED-已批准 REJECTED-已拒绝
     */
    private String approvalStatus;

    /**
     * 申请原因
     */
    private String reason;

    /**
     * 备注
     */
    private String remark;

    /**
     * 法人主体ID
     */
    private Long legalEntityId;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 删除标识
     */
    @TableLogic
    private Integer deleted;
}
