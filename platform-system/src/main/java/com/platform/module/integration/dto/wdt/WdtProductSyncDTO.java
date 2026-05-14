package com.platform.module.integration.dto.wdt;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 旺店通商品同步DTO
 */
@Data
@Schema(description = "旺店通商品同步DTO")
public class WdtProductSyncDTO {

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

    @Schema(description = "销售价格")
    private BigDecimal salePrice;

    @Schema(description = "商品图片URL")
    private String imageUrl;

    @Schema(description = "状态(1-启用 0-停用)")
    private Integer status;

    @Schema(description = "备注")
    private String remark;
}
