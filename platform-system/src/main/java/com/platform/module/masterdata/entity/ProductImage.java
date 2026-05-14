package com.platform.module.masterdata.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商品图片实体类
 */
@Data
@TableName("tb_product_image")
public class ProductImage implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long productId;       // 所属商品ID
    private String imageUrl;      // 图片URL
    private String imageType;     // 图片类型：main-主图 detail-详情图 sku-SKU图
    private Integer sortOrder;    // 排序
    private Integer isMain;       // 是否主图：0-否 1-是

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
