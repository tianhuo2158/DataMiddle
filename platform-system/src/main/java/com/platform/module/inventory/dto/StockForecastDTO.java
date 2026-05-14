package com.platform.module.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Stock Forecast Query DTO
 *
 * @author platform
 * @since 2026-01-16
 */
@Data
@Schema(description = "Stock forecast query parameters")
public class StockForecastDTO {

    @Schema(description = "Legal entity ID")
    private Long legalEntityId;

    @Schema(description = "Warehouse code")
    private String warehouseCode;

    @Schema(description = "Product code")
    private String productCode;

    @Schema(description = "Product category")
    private String category;

    @Schema(description = "Forecast days", example = "30")
    private Integer forecastDays = 30;

    @Schema(description = "History data days", example = "90")
    private Integer historyDays = 90;

    @Schema(description = "Forecast method: SIMPLE-Simple average, WEIGHTED-Weighted average, LINEAR-Linear regression", example = "WEIGHTED")
    private String method = "WEIGHTED";

    @Schema(description = "Safety stock multiplier", example = "1.5")
    private Double safetyStockMultiplier = 1.5;
}
