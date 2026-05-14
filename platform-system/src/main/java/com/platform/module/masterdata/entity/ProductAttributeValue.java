package com.platform.module.masterdata.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商品属性值实体类
 */
@Data
@TableName("tb_product_attribute_value")
public class ProductAttributeValue implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long attributeId;     // 所属属性ID
    private String attrValue;     // 属性值
    private String attrValueExt;  // 属性值扩展（如颜色的色值）
    private Integer sortOrder;    // 排序
    private Integer status;       // 状态：0-禁用 1-启用

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
