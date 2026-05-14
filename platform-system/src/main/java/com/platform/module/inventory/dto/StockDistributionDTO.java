package com.platform.module.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 库存分布分析查询DTO
 *
 * @author platform
 * @since 2026-01-16
 */
@Data
@Schema(description = "库存分布分析查询条件")
public class StockDistributionDTO {

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "仓库编码")
    private String warehouseCode;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品类别")
    private String category;

    @Schema(description = "分析维度: BY_WAREHOUSE-按仓库, BY_PRODUCT-按商品, BY_CATEGORY-按类别")
    private String dimension;
}
