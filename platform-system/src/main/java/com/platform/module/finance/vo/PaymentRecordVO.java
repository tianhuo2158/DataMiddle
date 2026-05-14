package com.platform.module.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 付款记录VO
 *
 * @author platform
 * @since 2026-03-23
 */
@Data
@Schema(description = "付款记录")
public class PaymentRecordVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "付款流水号")
    private String paymentNo;

    @Schema(description = "实际付款金额")
    private BigDecimal paymentAmount;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "付款日期")
    private LocalDate paymentDate;

    @Schema(description = "付款方式")
    private String paymentMethod;

    @Schema(description = "银行流水号")
    private String transactionRef;

    @Schema(description = "付款状态")
    private String paymentStatus;

    @Schema(description = "付款操作人")
    private String operator;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
