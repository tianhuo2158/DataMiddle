package com.platform.module.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 收款记录VO
 *
 * @author platform
 * @since 2026-03-27
 */
@Data
@Schema(description = "收款记录")
public class CollectionRecordVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "收款流水号")
    private String collectionNo;

    @Schema(description = "本次收款金额")
    private BigDecimal collectionAmount;

    @Schema(description = "收款日期")
    private LocalDate collectionDate;

    @Schema(description = "收款方式")
    private String paymentMethod;

    @Schema(description = "开户银行")
    private String bankName;

    @Schema(description = "银行账号")
    private String bankAccount;

    @Schema(description = "银行/支付流水号")
    private String transactionNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "操作人")
    private String createBy;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
