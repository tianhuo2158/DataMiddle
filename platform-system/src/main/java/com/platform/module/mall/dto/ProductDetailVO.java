package com.platform.module.mall.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 商品详情VO
 */
@Data
@Schema(description = "商品详情VO")
public class ProductDetailVO {
    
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
    
    @Schema(description = "商品描述")
    private String description;
    
    @Schema(description = "商品图片列表")
    private List<String> images;
    
    @Schema(description = "库存")
    private Integer stock;
    
    @Schema(description = "分类名称")
    private String categoryName;
    
    @Schema(description = "商品属性")
    private Map<String, String> attributes;

    @Schema(description = "门店ID（多商家）")
    private Long storeId;

    @Schema(description = "门店名称（多商家）")
    private String storeName;
}
