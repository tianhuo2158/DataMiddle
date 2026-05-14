package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * ABC Classification Analysis Result VO
 *
 * @author platform
 * @since 2026-01-16
 */
@Data
@Schema(description = "ABC Classification Analysis Result")
public class AbcAnalysisVO {

    @Schema(description = "Analysis dimension: VALUE, QUANTITY, TURNOVER")
    private String dimension;

    @Schema(description = "Category A percentage")
    private Integer aPercentage;

    @Schema(description = "Category B percentage")
    private Integer bPercentage;

    @Schema(description = "Category C percentage")
    private Integer cPercentage;

    @Schema(description = "Total products count")
    private Integer totalProducts;

    @Schema(description = "Total value/quantity")
    private BigDecimal totalValue;

    @Schema(description = "Category details list")
    private List<CategoryDetail> details;

    @Schema(description = "Category summary")
    private CategorySummary summary;

    @Data
    @Schema(description = "ABC Category Detail")
    public static class CategoryDetail {
        @Schema(description = "Product code")
        private String productCode;

        @Schema(description = "Product name")
        private String productName;

        @Schema(description = "Warehouse code")
        private String warehouseCode;

        @Schema(description = "Warehouse name")
        private String warehouseName;

        @Schema(description = "Stock quantity")
        private BigDecimal quantity;

        @Schema(description = "Stock value")
        private BigDecimal value;

        @Schema(description = "Turnover rate")
        private BigDecimal turnoverRate;

        @Schema(description = "Cumulative percentage")
        private BigDecimal cumulativePercentage;

        @Schema(description = "ABC class: A, B, C")
        private String abcClass;

        @Schema(description = "Management suggestion")
        private String suggestion;
    }

    @Data
    @Schema(description = "ABC Category Summary")
    public static class CategorySummary {
        @Schema(description = "Category A product count")
        private Integer aClassCount;

        @Schema(description = "Category A product value")
        private BigDecimal aClassValue;

        @Schema(description = "Category A value percentage")
        private BigDecimal aClassPercentage;

        @Schema(description = "Category B product count")
        private Integer bClassCount;

        @Schema(description = "Category B product value")
        private BigDecimal bClassValue;

        @Schema(description = "Category B value percentage")
        private BigDecimal bClassPercentage;

        @Schema(description = "Category C product count")
        private Integer cClassCount;

        @Schema(description = "Category C product value")
        private BigDecimal cClassValue;

        @Schema(description = "Category C value percentage")
        private BigDecimal cClassPercentage;
    }
}
