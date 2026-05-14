package com.platform.module.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 滞销商品分析查询DTO
 *
 * @author platform
 * @since 2026-01-16
 */
@Data
@Schema(description = "滞销商品分析查询条件")
public class SlowMovingAnalysisDTO {

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "仓库编码")
    private String warehouseCode;

    @Schema(description = "滞销天数阈值(默认90天)")
    private Integer daysThreshold = 90;

    @Schema(description = "最小库存数量(只统计库存大于此值的商品)")
    private Integer minQuantity = 0;

    @Schema(description = "排序字段: DAYS-滞销天数, QUANTITY-库存数量, COST-库存成本")
    private String orderBy = "DAYS";

    @Schema(description = "排序方向: ASC-升序, DESC-降序")
    private String orderDir = "DESC";
}
