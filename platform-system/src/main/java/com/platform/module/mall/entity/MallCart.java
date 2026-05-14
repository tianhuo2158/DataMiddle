package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车实体类
 */
@Data
@TableName("mall_cart")
public class MallCart {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 门店ID（多商家）
     */
    private Long storeId;

    /**
     * 该门店小程序的OpenID
     */
    private String openid;

    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品名称（冗余）
     */
    private String productName;
    
    /**
     * 商品主图（冗余）
     */
    private String productImage;
    
    /**
     * 商品单价（冗余）
     */
    private BigDecimal productPrice;
    
    /**
     * 购买数量
     */
    private Integer quantity;
    
    /**
     * 是否选中(0-否 1-是)
     */
    private Integer selected;
    
    /**
     * 商品规格
     */
    private String specification;
    
    /**
     * 商品库存（冗余）
     */
    private Integer stock;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
