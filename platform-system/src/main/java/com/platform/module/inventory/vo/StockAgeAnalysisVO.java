package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Stock Age Analysis Result VO
 *
 * @author platform
 * @since 2026-01-16
 */
@Data
@Schema(description = "Stock Age Analysis Result")
public class StockAgeAnalysisVO {

    @Schema(description = "Analysis date")
    private LocalDate analysisDate;

    @Schema(description = "Total stock quantity")
    private BigDecimal totalQuantity;

    @Schema(description = "Total stock cost")
    private BigDecimal totalCost;

    @Schema(description = "Average age (days)")
    private BigDecimal avgAgeDays;

    @Schema(description = "Details list")
    private List<AgeDetail> details;

    @Schema(description = "Age range statistics")
    private AgeRangeStatistics rangeStatistics;

    @Data
    @Schema(description = "Age Detail")
    public static class AgeDetail {
        @Schema(description = "Dimension name")
        private String dimensionName;

        @Schema(description = "Dimension code")
        private String dimensionCode;

        @Schema(description = "Stock quantity")
        private BigDecimal quantity;

        @Schema(description = "Stock cost")
        private BigDecimal cost;

        @Schema(description = "Average age (days)")
        private BigDecimal avgAgeDays;

        @Schema(description = "Maximum age (days)")
        private Integer maxAgeDays;

        @Schema(description = "Minimum age (days)")
        private Integer minAgeDays;

        @Schema(description = "Age range")
        private String ageRange;

        @Schema(description = "Risk level: LOW, MEDIUM, HIGH")
        private String riskLevel;

        @Schema(description = "Suggestion")
        private String suggestion;
    }

    @Data
    @Schema(description = "Age Range Statistics")
    public static class AgeRangeStatistics {
        @Schema(description = "Stock quantity 0-30 days")
        private BigDecimal qty0To30;

        @Schema(description = "Stock quantity 31-60 days")
        private BigDecimal qty31To60;

        @Schema(description = "Stock quantity 61-90 days")
        private BigDecimal qty61To90;

        @Schema(description = "Stock quantity 91-180 days")
        private BigDecimal qty91To180;

        @Schema(description = "Stock quantity over 180 days")
        private BigDecimal qtyOver180;

        @Schema(description = "Percentage 0-30 days")
        private BigDecimal percentage0To30;

        @Schema(description = "Percentage 31-60 days")
        private BigDecimal percentage31To60;

        @Schema(description = "Percentage 61-90 days")
        private BigDecimal percentage61To90;

        @Schema(description = "Percentage 91-180 days")
        private BigDecimal percentage91To180;

        @Schema(description = "Percentage over 180 days")
        private BigDecimal percentageOver180;
    }
}
