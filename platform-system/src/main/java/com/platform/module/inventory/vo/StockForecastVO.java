package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Stock Forecast Result VO
 *
 * @author platform
 * @since 2026-01-16
 */
@Data
@Schema(description = "Stock Forecast Result")
public class StockForecastVO {

    @Schema(description = "Forecast date")
    private LocalDate forecastDate;

    @Schema(description = "Forecast days")
    private Integer forecastDays;

    @Schema(description = "Forecast method")
    private String method;

    @Schema(description = "Current total stock")
    private BigDecimal currentStock;

    @Schema(description = "Forecast total demand")
    private BigDecimal forecastDemand;

    @Schema(description = "Suggested replenishment quantity")
    private BigDecimal suggestedReplenishment;

    @Schema(description = "Forecast details list")
    private List<ForecastDetail> details;

    @Schema(description = "Forecast summary")
    private ForecastSummary summary;

    @Data
    @Schema(description = "Forecast Detail")
    public static class ForecastDetail {
        @Schema(description = "Product code")
        private String productCode;

        @Schema(description = "Product name")
        private String productName;

        @Schema(description = "Warehouse code")
        private String warehouseCode;

        @Schema(description = "Warehouse name")
        private String warehouseName;

        @Schema(description = "Current stock")
        private BigDecimal currentStock;

        @Schema(description = "Available stock")
        private BigDecimal availableStock;

        @Schema(description = "Locked stock")
        private BigDecimal lockedStock;

        @Schema(description = "Historical daily outbound average")
        private BigDecimal avgDailyOutbound;

        @Schema(description = "Forecast daily demand")
        private BigDecimal forecastDailyDemand;

        @Schema(description = "Forecast total demand")
        private BigDecimal forecastTotalDemand;

        @Schema(description = "Safety stock")
        private BigDecimal safetyStock;

        @Schema(description = "Suggested replenishment quantity")
        private BigDecimal suggestedQty;

        @Schema(description = "Expected stockout date")
        private LocalDate expectedStockoutDate;

        @Schema(description = "Days of stock available")
        private Integer daysOfStock;

        @Schema(description = "Stock status: SUFFICIENT, WARNING, CRITICAL")
        private String stockStatus;

        @Schema(description = "Replenishment priority: HIGH, MEDIUM, LOW")
        private String priority;
    }

    @Data
    @Schema(description = "Forecast Summary")
    public static class ForecastSummary {
        @Schema(description = "Products need replenishment count")
        private Integer needReplenishmentCount;

        @Schema(description = "Sufficient stock products count")
        private Integer sufficientCount;

        @Schema(description = "Warning stock products count")
        private Integer warningCount;

        @Schema(description = "Critical stock products count")
        private Integer criticalCount;

        @Schema(description = "Total suggested replenishment value")
        private BigDecimal totalReplenishmentValue;

        @Schema(description = "Average days of stock")
        private BigDecimal avgDaysOfStock;
    }
}
