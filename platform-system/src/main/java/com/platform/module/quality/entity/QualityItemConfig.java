package com.platform.module.quality.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 质检项配置实体类
 */
@Data
@TableName("quality_item_config")
public class QualityItemConfig {
    
    /**
     * 配置ID
     */
    @TableId(value = "config_id", type = IdType.AUTO)
    private Long configId;
    
    /**
     * 质检项编码
     */
    private String itemCode;
    
    /**
     * 质检项名称
     */
    private String itemName;
    
    /**
     * 项目类型:1外观,2尺寸,3性能,4其他
     */
    private Integer itemType;
    
    /**
     * 标准描述
     */
    private String standardDesc;
    
    /**
     * 是否必检:1是,0否
     */
    private Integer isRequired;
    
    /**
     * 排序
     */
    private Integer sortOrder;
    
    /**
     * 是否启用:1启用,0禁用
     */
    private Integer isActive;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 创建人
     */
    private String createBy;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 更新人
     */
    private String updateBy;
}
