package com.platform.module.masterdata.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商品属性实体类
 */
@Data
@TableName("tb_product_attribute")
public class ProductAttribute implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long categoryId;      // 所属分类ID
    private String attrCode;      // 属性编码
    private String attrName;      // 属性名称
    private String attrType;      // 属性类型：TEXT-文本 SELECT-单选 MULTI_SELECT-多选
    private String inputType;     // 录入方式：manual-手工录入 select-从列表选择
    private Integer sortOrder;    // 排序
    private Integer isRequired;   // 是否必填：0-否 1-是
    private Integer isSearchable; // 是否可搜索：0-否 1-是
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
