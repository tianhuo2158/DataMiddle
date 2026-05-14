package com.platform.module.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 收款记录DTO
 *
 * @author platform
 * @since 2026-03-27
 */
@Data
@Schema(description = "收款记录参数")
public class CollectionRecordDTO {

    @NotNull(message = "应收账款ID不能为空")
    @Schema(description = "应收账款ID")
    private Long arId;

    @NotNull(message = "收款金额不能为空")
    @DecimalMin(value = "0.01", message = "收款金额必须大于0")
    @Schema(description = "本次收款金额")
    private BigDecimal collectionAmount;

    @NotNull(message = "收款日期不能为空")
    @Schema(description = "收款日期")
    private LocalDate collectionDate;

    @NotBlank(message = "收款方式不能为空")
    @Schema(description = "收款方式 BANK_TRANSFER/ALIPAY/WECHAT/CASH/OTHER")
    private String paymentMethod;

    @Schema(description = "开户银行")
    private String bankName;

    @Schema(description = "银行账号")
    private String bankAccount;

    @Schema(description = "银行/支付流水号")
    private String transactionNo;

    @Schema(description = "备注")
    private String remark;
}
