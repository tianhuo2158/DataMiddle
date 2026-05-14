package com.platform.module.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 活动商品关联表（指定参与活动的商品及其特价）
 */
@Data
@TableName("mall_activity_product")
public class ActivityProduct {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 活动ID */
    private Long activityId;

    /** 商品ID */
    private Long productId;

    /** 商品编码（冗余） */
    private String productCode;

    /** 商品名称（冗余） */
    private String productName;

    /** 商品图片（冗余） */
    private String productImage;

    /** SKU ID（null=不区分规格） */
    private Long skuId;

    /** 活动价格（秒杀价/折扣价，null=按活动规则计算） */
    private BigDecimal activityPrice;

    /** 活动折扣率（如0.8=8折，null=按活动规则） */
    private BigDecimal discountRate;

    /** 活动库存（0=不限） */
    private Integer activityStock;

    /** 已售出数量 */
    private Integer soldCount;

    /** 每人限购数量（0=不限，优先于活动设置） */
    private Integer limitPerUser;

    /** 排序 */
    private Integer sortOrder;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
