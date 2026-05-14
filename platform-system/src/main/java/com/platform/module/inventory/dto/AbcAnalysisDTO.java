package com.platform.module.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * ABC Classification Analysis Query DTO
 *
 * @author platform
 * @since 2026-01-16
 */
@Data
@Schema(description = "ABC Classification Analysis Query")
public class AbcAnalysisDTO {

    @Schema(description = "Legal entity ID")
    private Long legalEntityId;

    @Schema(description = "Warehouse code")
    private String warehouseCode;

    @Schema(description = "Product category")
    private String category;

    @Schema(description = "Analysis dimension: VALUE, QUANTITY, TURNOVER", example = "VALUE")
    private String dimension = "VALUE";

    @Schema(description = "Category A percentage (default 70%)", example = "70")
    private Integer aPercentage = 70;

    @Schema(description = "Category B percentage (default 20%)", example = "20")
    private Integer bPercentage = 20;

    @Schema(description = "Statistics start date (for turnover analysis)")
    private LocalDate startDate;

    @Schema(description = "Statistics end date (for turnover analysis)")
    private LocalDate endDate;
}
