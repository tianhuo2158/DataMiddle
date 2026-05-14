package com.platform.module.masterdata.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品视图对象（完全对应Product实体类）
 *
 * @author platform
 * @since 2026-01-02
 */
@Data
@Schema(description = "商品视图对象")
public class ProductVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品类型")
    private String productType;

    @Schema(description = "规格")
    private String productSpec;

    @Schema(description = "商品图片URL")
    private String productImage;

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

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新人")
    private String updateBy;
}
