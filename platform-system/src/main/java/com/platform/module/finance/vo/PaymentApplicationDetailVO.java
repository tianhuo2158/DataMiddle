package com.platform.module.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 付款申请详情VO
 *
 * @author platform
 * @since 2026-03-23
 */
@Data
@Schema(description = "付款申请详情")
public class PaymentApplicationDetailVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "付款申请单号")
    private String applicationNo;

    @Schema(description = "法人主体名称")
    private String legalEntityName;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "申请付款金额")
    private BigDecimal applyAmount;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "收款账户")
    private String receivingAccount;

    @Schema(description = "收款银行名称")
    private String receivingBank;

    @Schema(description = "期望付款日期")
    private LocalDate expectedPayDate;

    @Schema(description = "审批状态")
    private String approvalStatus;

    @Schema(description = "审批人")
    private String approvedBy;

    @Schema(description = "审批时间")
    private LocalDateTime approvedTime;

    @Schema(description = "审批意见")
    private String approvalComment;

    @Schema(description = "付款状态")
    private String paymentStatus;

    @Schema(description = "申请人")
    private String applicant;

    @Schema(description = "申请部门")
    private String department;

    @Schema(description = "申请原因")
    private String applyReason;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "关联应付账款列表")
    private List<AccountPayableDetailVO> relatedPayables;

    @Schema(description = "付款记录列表")
    private List<PaymentRecordVO> paymentRecords;
}
