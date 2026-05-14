package com.platform.module.masterdata.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品SKU实体类（规格）
 */
@Data
@TableName("tb_product_sku")
public class ProductSku implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long productId;       // 所属商品ID
    private String skuCode;       // SKU编码
    private String skuName;       // SKU名称（如：红色/XL）
    private String specValues;    // 规格值JSON（如：{"颜色":"红色","尺寸":"XL"}）
    private BigDecimal purchasePrice; // 采购价
    private BigDecimal salePrice;     // 销售价
    private String skuImage;      // SKU图片
    private Integer sortOrder;    // 排序
    private Integer status;       // 状态：0-停用 1-启用

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;
}
