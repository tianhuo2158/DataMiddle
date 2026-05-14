package com.platform.module.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 付款执行DTO
 *
 * @author platform
 * @since 2026-03-23
 */
@Data
@Schema(description = "付款执行数据传输对象")
public class PaymentExecuteDTO {

    @Schema(description = "付款申请ID", required = true)
    private Long applicationId;

    @Schema(description = "实际付款金额", required = true)
    private BigDecimal paymentAmount;

    @Schema(description = "付款日期", required = true)
    private LocalDate paymentDate;

    @Schema(description = "付款方式 BANK_TRANSFER/CASH/CHECK/ONLINE")
    private String paymentMethod;

    @Schema(description = "付款账户")
    private String paymentAccount;

    @Schema(description = "收款账户")
    private String receivingAccount;

    @Schema(description = "银行流水号/交易参考号")
    private String transactionRef;

    @Schema(description = "附件URL（付款凭证）")
    private String attachmentUrl;

    @Schema(description = "备注")
    private String remark;
}
