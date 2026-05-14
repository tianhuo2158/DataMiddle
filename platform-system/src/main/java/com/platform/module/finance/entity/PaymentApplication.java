package com.platform.module.finance.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 付款申请单实体类
 *
 * @author platform
 * @since 2026-03-23
 */
@Data
@TableName("tb_payment_application")
@Schema(description = "付款申请单")
public class PaymentApplication implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "付款申请单号")
    private String applicationNo;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "法人主体名称")
    private String legalEntityName;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "关联应付账款ID（多个逗号分隔）")
    private String apIds;

    @Schema(description = "申请付款金额")
    private BigDecimal applyAmount;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "付款方式 BANK_TRANSFER-银行转账 CASH-现金 CHECK-支票 ONLINE-网银")
    private String paymentMethod;

    @Schema(description = "付款账户")
    private String paymentAccount;

    @Schema(description = "收款账户（供应商银行账户）")
    private String receivingAccount;

    @Schema(description = "收款银行名称")
    private String receivingBank;

    @Schema(description = "期望付款日期")
    private LocalDate expectedPayDate;

    @Schema(description = "申请原因")
    private String applyReason;

    @Schema(description = "审批状态 PENDING-待审批 APPROVED-已审批 REJECTED-已拒绝 CANCELLED-已取消")
    private String approvalStatus;

    @Schema(description = "审批人")
    private String approvedBy;

    @Schema(description = "审批时间")
    private LocalDateTime approvedTime;

    @Schema(description = "审批意见")
    private String approvalComment;

    @Schema(description = "付款状态 PENDING-待付款 PAID-已付款 PARTIAL-部分付款")
    private String paymentStatus;

    @Schema(description = "申请人")
    private String applicant;

    @Schema(description = "申请部门")
    private String department;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建人")
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新人")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Schema(description = "删除标志 0-未删除 1-已删除")
    @TableLogic
    private Integer isDeleted;
}
