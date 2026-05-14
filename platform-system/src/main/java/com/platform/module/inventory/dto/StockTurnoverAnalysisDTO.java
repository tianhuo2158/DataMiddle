package com.platform.module.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 库存周转率分析查询DTO
 *
 * @author platform
 * @since 2026-01-16
 */
@Data
@Schema(description = "库存周转率分析查询条件")
public class StockTurnoverAnalysisDTO {

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "仓库编码")
    private String warehouseCode;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品类别")
    private String category;

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;

    @Schema(description = "分组维度：WAREHOUSE-仓库, PRODUCT-商品, CATEGORY-类别", example = "WAREHOUSE")
    private String groupBy = "WAREHOUSE";

    @Schema(description = "最小周转率阈值（筛选低于此值的）")
    private Double minTurnoverRate;

    @Schema(description = "最大周转率阈值（筛选高于此值的）")
    private Double maxTurnoverRate;
}
