package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存优化建议实体
 *
 * @author platform
 * @since 2026-02-13
 */
@Data
@TableName("inventory_optimization_suggestion")
public class InventoryOptimizationSuggestion {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 法人主体ID
     */
    private Long legalEntityId;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 建议类型
     */
    private String suggestionType;

    /**
     * 当前库存
     */
    private Integer currentStock;

    /**
     * 建议库存
     */
    private Integer suggestedStock;

    /**
     * 调整数量
     */
    private Integer adjustmentQuantity;

    /**
     * 优化原因
     */
    private String optimizationReason;

    /**
     * 预期收益
     */
    private BigDecimal expectedBenefit;

    /**
     * 建议优先级
     */
    private String priority;

    /**
     * 实施状态
     */
    private String implementationStatus;

    /**
     * 实施结果
     */
    private String implementationResult;

    /**
     * 实际收益
     */
    private BigDecimal actualBenefit;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
