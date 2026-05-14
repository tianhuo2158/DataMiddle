package com.platform.module.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 应付账款账龄分析VO
 *
 * @author platform
 * @since 2026-03-23
 */
@Data
@Schema(description = "应付账款账龄分析")
public class PayableAgingVO {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "未到期金额")
    private BigDecimal notDueAmount;

    @Schema(description = "0-30天逾期金额")
    private BigDecimal overdue0to30;

    @Schema(description = "31-60天逾期金额")
    private BigDecimal overdue31to60;

    @Schema(description = "61-90天逾期金额")
    private BigDecimal overdue61to90;

    @Schema(description = "90天以上逾期金额")
    private BigDecimal overdueOver90;

    @Schema(description = "未付总金额")
    private BigDecimal totalUnpaid;

    @Schema(description = "账款笔数")
    private Integer apCount;
}
