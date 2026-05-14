package com.platform.module.mall.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车视图对象
 */
@Data
public class CartVO {
    
    /**
     * 购物车ID
     */
    private Long id;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品编码
     */
    private String productCode;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 商品图片
     */
    private String productImage;
    
    /**
     * 商品价格
     */
    private BigDecimal productPrice;
    
    /**
     * 规格
     */
    private String specification;
    
    /**
     * 数量
     */
    private Integer quantity;
    
    /**
     * 是否选中
     */
    private Boolean selected;
    
    /**
     * 小计金额
     */
    private BigDecimal subtotal;
    
    /**
     * 库存数量
     */
    private Integer stockQuantity;
    
    /**
     * 是否有货
     */
    private Boolean inStock;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
