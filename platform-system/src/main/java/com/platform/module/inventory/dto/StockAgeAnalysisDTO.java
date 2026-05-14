package com.platform.module.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Stock Age Analysis Query DTO
 *
 * @author platform
 * @since 2026-01-16
 */
@Data
@Schema(description = "Stock age analysis query parameters")
public class StockAgeAnalysisDTO {

    @Schema(description = "Legal entity ID")
    private Long legalEntityId;

    @Schema(description = "Warehouse code")
    private String warehouseCode;

    @Schema(description = "Product code")
    private String productCode;

    @Schema(description = "Product category")
    private String category;

    @Schema(description = "Group by dimension: WAREHOUSE-Warehouse, PRODUCT-Product, CATEGORY-Category, AGE_RANGE-Age range", example = "AGE_RANGE")
    private String groupBy = "AGE_RANGE";

    @Schema(description = "Minimum age days")
    private Integer minDays;

    @Schema(description = "Maximum age days")
    private Integer maxDays;

    @Schema(description = "Include cost information", example = "true")
    private Boolean includeCost = true;
}
