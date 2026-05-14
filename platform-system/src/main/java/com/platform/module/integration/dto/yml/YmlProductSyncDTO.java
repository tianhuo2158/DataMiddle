package com.platform.module.integration.dto.yml;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 云牧联商品同步DTO
 */
@Data
@Schema(description = "云牧联商品同步DTO")
public class YmlProductSyncDTO {

    @Schema(description = "中台商品编码")
    private String platformProductCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品类型(1-原料 2-半成品 3-成品 4-耗材)")
    private Integer productType;

    @Schema(description = "规格")
    private String specification;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "标准成本")
    private BigDecimal standardCost;

    @Schema(description = "状态(1-启用 0-停用)")
    private Integer status;
}
