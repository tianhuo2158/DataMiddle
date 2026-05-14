package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 库存统计视图对象
 *
 * @author platform
 * @since 2026-01-04
 */
@Data
@Schema(description = "库存统计信息")
public class StockStatisticsVO {

    @Schema(description = "商品总数")
    private Integer totalProducts;

    @Schema(description = "库存总量")
    private Integer totalQuantity;

    @Schema(description = "可用库存总量")
    private Integer totalAvailableQuantity;

    @Schema(description = "锁定库存总量")
    private Integer totalLockedQuantity;

    @Schema(description = "在途库存总量")
    private Integer totalInTransitQuantity;

    @Schema(description = "库存总金额")
    private BigDecimal totalAmount;

    @Schema(description = "预警商品数")
    private Integer alertProductCount;

    @Schema(description = "低库存商品数")
    private Integer lowStockCount;

    @Schema(description = "超库存商品数")
    private Integer highStockCount;

    @Schema(description = "零库存商品数")
    private Integer zeroStockCount;
}
