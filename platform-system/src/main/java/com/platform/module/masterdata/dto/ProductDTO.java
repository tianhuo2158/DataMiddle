package com.platform.module.masterdata.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品数据传输对象（完全对应Product实体类）
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@Schema(description = "商品数据传输对象")
public class ProductDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @NotBlank(message = "商品编码不能为空")
    @Schema(description = "商品编码", required = true)
    private String productCode;

    @NotBlank(message = "商品名称不能为空")
    @Schema(description = "商品名称", required = true)
    private String productName;

    @Schema(description = "商品类型")
    private String productType;

    @Schema(description = "规格")
    private String productSpec;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "采购价")
    private BigDecimal purchasePrice;

    @Schema(description = "销售价")
    private BigDecimal salePrice;

    @Schema(description = "状态: 0-停用 1-启用")
    private Integer status;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;
}
