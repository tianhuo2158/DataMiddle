package com.platform.module.masterdata.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商品分类实体类
 */
@Data
@TableName("tb_product_category")
public class ProductCategory implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long parentId;        // 父分类ID，0表示顶级
    private String categoryCode;  // 分类编码
    private String categoryName;  // 分类名称
    private String categoryPath;  // 分类路径（如：1/2/3）
    private Integer level;        // 层级（1/2/3）
    private Integer sortOrder;    // 排序
    private String icon;          // 分类图标
    private String description;   // 描述
    private Integer status;       // 状态：0-禁用 1-启用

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
