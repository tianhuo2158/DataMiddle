package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 门店商品关联表
 * 门店管理员从供应链主数据中圈选可售商品，支持设置门店专属价格
 */
@Data
@TableName("mall_store_product")
public class StoreProduct {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 门店ID */
    private Long storeId;

    /** 商品ID（tb_product.id） */
    private Long productId;

    /** 商品编码（冗余） */
    private String productCode;

    /** 门店专属价格（NULL = 沿用商品 sale_price） */
    private BigDecimal storePrice;

    /** 门店内排序 */
    private Integer sort;

    /** 是否门店推荐 */
    private Integer isRecommend;

    /** 是否首页精选 */
    private Integer isFeatured;

    /** 状态：1-上架 0-下架 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
