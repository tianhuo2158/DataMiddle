package com.platform.module.quality.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 质检项明细实体类
 */
@Data
@TableName("quality_inspection_item")
public class QualityInspectionItem {
    
    /**
     * 明细ID
     */
    @TableId(value = "item_id", type = IdType.AUTO)
    private Long itemId;
    
    /**
     * 质检单ID
     */
    private Long inspectionId;
    
    /**
     * 质检项配置ID
     */
    private Long configId;
    
    /**
     * 质检项名称
     */
    private String itemName;
    
    /**
     * 项目类型:1外观,2尺寸,3性能,4其他
     */
    private Integer itemType;
    
    /**
     * 标准值
     */
    private String standardValue;
    
    /**
     * 实测值
     */
    private String actualValue;
    
    /**
     * 是否合格:1合格,0不合格
     */
    private Integer isQualified;
    
    /**
     * 检验结果描述
     */
    private String inspectionResult;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
