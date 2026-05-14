package com.platform.module.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 应收账款账龄分析VO
 *
 * @author platform
 * @since 2026-03-27
 */
@Data
@Schema(description = "应收账款账龄分析")
public class ReceivableAgingVO {

    @Schema(description = "0-30天待收金额")
    private BigDecimal amount0to30 = BigDecimal.ZERO;

    @Schema(description = "0-30天笔数")
    private Integer count0to30 = 0;

    @Schema(description = "31-60天待收金额")
    private BigDecimal amount31to60 = BigDecimal.ZERO;

    @Schema(description = "31-60天笔数")
    private Integer count31to60 = 0;

    @Schema(description = "61-90天待收金额")
    private BigDecimal amount61to90 = BigDecimal.ZERO;

    @Schema(description = "61-90天笔数")
    private Integer count61to90 = 0;

    @Schema(description = "90天以上待收金额")
    private BigDecimal amountOver90 = BigDecimal.ZERO;

    @Schema(description = "90天以上笔数")
    private Integer countOver90 = 0;

    @Schema(description = "合计待收金额")
    private BigDecimal totalOutstanding = BigDecimal.ZERO;

    @Schema(description = "客户账龄明细")
    private List<CustomerAgingItem> details;

    @Data
    @Schema(description = "客户账龄明细项")
    public static class CustomerAgingItem {
        @Schema(description = "客户ID")
        private Long customerId;
        @Schema(description = "客户名称")
        private String customerName;
        @Schema(description = "0-30天")
        private BigDecimal amount0to30 = BigDecimal.ZERO;
        @Schema(description = "31-60天")
        private BigDecimal amount31to60 = BigDecimal.ZERO;
        @Schema(description = "61-90天")
        private BigDecimal amount61to90 = BigDecimal.ZERO;
        @Schema(description = "90天+")
        private BigDecimal amountOver90 = BigDecimal.ZERO;
        @Schema(description = "合计")
        private BigDecimal total = BigDecimal.ZERO;
    }
}
