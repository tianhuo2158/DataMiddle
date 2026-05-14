package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品列表VO
 */
@Data
@Schema(description = "商品列表VO")
public class ProductListVO {
    
    @Schema(description = "商品ID")
    private Long id;
    
    @Schema(description = "商品编码")
    private String productCode;
    
    @Schema(description = "商品名称")
    private String productName;
    
    @Schema(description = "规格")
    private String specification;
    
    @Schema(description = "单位")
    private String unit;
    
    @Schema(description = "销售价格")
    private BigDecimal salePrice;
    
    @Schema(description = "商品图片")
    private String image;
    
    @Schema(description = "库存")
    private Integer stock;
    
    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "门店ID（多商家）")
    private Long storeId;

    @Schema(description = "门店名称（多商家）")
    private String storeName;

    @Schema(description = "门店专属价格（null=沿用商品原价）")
    private java.math.BigDecimal storePrice;

    @Schema(description = "是否门店推荐")
    private Boolean isRecommend;

    @Schema(description = "是否首页精选")
    private Boolean isFeatured;
}
