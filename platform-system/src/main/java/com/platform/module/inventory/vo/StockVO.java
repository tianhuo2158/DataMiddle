package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 库存视图对象
 *
 * @author platform
 * @since 2026-01-04
 */
@Data
@Schema(description = "库存信息")
public class StockVO {

    @Schema(description = "库存ID")
    private Long id;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品类型")
    private String productType;

    @Schema(description = "商品类型名称")
    private String productTypeName;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "法人主体名称")
    private String legalEntityName;

    @Schema(description = "可用库存")
    private Integer availableQuantity;

    @Schema(description = "锁定库存")
    private Integer lockedQuantity;

    @Schema(description = "在途库存")
    private Integer inTransitQuantity;

    @Schema(description = "总库存")
    private Integer totalQuantity;

    @Schema(description = "最小库存")
    private Integer minStock;

    @Schema(description = "最大库存")
    private Integer maxStock;

    @Schema(description = "预警状态：0-正常 1-低于最小库存 2-超过最大库存")
    private Integer alertStatus;

    @Schema(description = "预警信息")
    private String alertMessage;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
