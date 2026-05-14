package com.platform.module.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 库存查询DTO
 *
 * @author platform
 * @since 2026-01-04
 */
@Data
@Schema(description = "库存查询条件")
public class StockQueryDTO {

    @Schema(description = "仓库ID")
    private Long warehouseId;
    
    @Schema(description = "仓库编码")
    private String warehouseCode;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称（模糊查询）")
    private String productName;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "商品类型")
    private Integer productType;

    @Schema(description = "预警类型: 1-低于最小库存 2-超过最大库存")
    private Integer alertType;
    
    @Schema(description = "状态: 0-未处理 1-已处理")
    private Integer status;
}
