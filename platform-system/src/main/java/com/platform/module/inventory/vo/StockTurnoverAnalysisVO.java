package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Stock Turnover Analysis Result VO
 *
 * @author platform
 * @since 2026-01-16
 */
@Data
@Schema(description = "Stock Turnover Analysis Result")
public class StockTurnoverAnalysisVO {

    @Schema(description = "Statistics start date")
    private LocalDate startDate;

    @Schema(description = "Statistics end date")
    private LocalDate endDate;

    @Schema(description = "Total days")
    private Integer totalDays;

    @Schema(description = "Overall average turnover rate")
    private BigDecimal overallTurnoverRate;

    @Schema(description = "Overall average turnover days")
    private BigDecimal overallTurnoverDays;

    @Schema(description = "Details list")
    private List<TurnoverDetail> details;

    @Schema(description = "Turnover grading statistics")
    private TurnoverGrading grading;

    @Data
    @Schema(description = "Turnover Detail")
    public static class TurnoverDetail {
        @Schema(description = "Dimension name")
        private String dimensionName;

        @Schema(description = "Dimension code")
        private String dimensionCode;

        @Schema(description = "Average stock quantity")
        private BigDecimal avgStock;

        @Schema(description = "Average stock value")
        private BigDecimal avgStockValue;

        @Schema(description = "Total outbound quantity")
        private BigDecimal totalOutQty;

        @Schema(description = "Total outbound value")
        private BigDecimal totalOutValue;

        @Schema(description = "Turnover rate (times/period)")
        private BigDecimal turnoverRate;

        @Schema(description = "Turnover days")
        private BigDecimal turnoverDays;

        @Schema(description = "Turnover grade: FAST, NORMAL, SLOW")
        private String turnoverGrade;
    }

    @Data
    @Schema(description = "Turnover Grading Statistics")
    public static class TurnoverGrading {
        @Schema(description = "Fast turnover count (>=12 times/year)")
        private Integer fastCount;

        @Schema(description = "Normal turnover count (4-12 times/year)")
        private Integer normalCount;

        @Schema(description = "Slow turnover count (<4 times/year)")
        private Integer slowCount;

        @Schema(description = "Fast turnover percentage")
        private BigDecimal fastPercentage;

        @Schema(description = "Normal turnover percentage")
        private BigDecimal normalPercentage;

        @Schema(description = "Slow turnover percentage")
        private BigDecimal slowPercentage;
    }
}
