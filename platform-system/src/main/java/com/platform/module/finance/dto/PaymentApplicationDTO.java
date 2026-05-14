package com.platform.module.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 付款申请DTO
 *
 * @author platform
 * @since 2026-03-23
 */
@Data
@Schema(description = "付款申请数据传输对象")
public class PaymentApplicationDTO {

    @Schema(description = "法人主体ID", required = true)
    private Long legalEntityId;

    @Schema(description = "供应商ID", required = true)
    private Long supplierId;

    @Schema(description = "关联应付账款ID列表（逗号分隔）", required = true)
    private String apIds;

    @Schema(description = "申请付款金额", required = true)
    private BigDecimal applyAmount;

    @Schema(description = "币种", defaultValue = "CNY")
    private String currency;

    @Schema(description = "付款方式 BANK_TRANSFER/CASH/CHECK/ONLINE")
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

    @Schema(description = "申请部门")
    private String department;

    @Schema(description = "备注")
    private String remark;
}
