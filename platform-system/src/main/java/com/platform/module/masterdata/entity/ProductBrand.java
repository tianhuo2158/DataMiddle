package com.platform.module.masterdata.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 品牌实体类
 */
@Data
@TableName("tb_product_brand")
public class ProductBrand implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String brandCode;     // 品牌编码
    private String brandName;     // 品牌名称
    private String brandLogo;     // 品牌Logo URL
    private String description;   // 品牌描述
    private String website;       // 官网地址
    private Integer sortOrder;    // 排序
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
