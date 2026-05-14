package com.platform.module.integration.dto.wms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * WMS商品同步DTO
 */
@Data
@Schema(description = "WMS商品同步DTO")
public class WmsProductSyncDTO {

    @Schema(description = "中台商品编码")
    private String platformProductCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "规格")
    private String specification;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "条码")
    private String barcode;

    @Schema(description = "标准成本")
    private BigDecimal standardCost;

    @Schema(description = "保质期天数")
    private Integer shelfLifeDays;

    @Schema(description = "是否需要批次管理")
    private Boolean batchManaged;

    @Schema(description = "状态(1-启用 0-停用)")
    private Integer status;
}
