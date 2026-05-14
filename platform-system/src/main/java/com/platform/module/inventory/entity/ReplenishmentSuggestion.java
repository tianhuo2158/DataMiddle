package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 补货建议实体
 *
 * @author platform
 * @since 2026-02-11
 */
@Data
@TableName("replenishment_suggestion")
public class ReplenishmentSuggestion {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名称（冗余）
     */
    private String productName;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余）
     */
    private String warehouseName;

    /**
     * 当前库存
     */
    private Integer currentStock;

    /**
     * 安全库存
     */
    private Integer safetyStock;

    /**
     * 补货点
     */
    private Integer reorderPoint;

    /**
     * 日均销量
     */
    private BigDecimal dailySalesAvg;

    /**
     * 销售趋势（RISING/STABLE/FALLING）
     */
    private String salesTrend;

    /**
     * 近30天销量
     */
    private Integer last30DaysSales;

    /**
     * 建议补货量
     */
    private Integer suggestedQty;

    /**
     * 最大库存
     */
    private Integer maxStock;

    /**
     * 预计缺货天数
     */
    private Integer shortageDays;

    /**
     * 优先级（URGENT/HIGH/NORMAL/LOW）
     */
    private String priority;

    /**
     * 状态（PENDING/APPROVED/REJECTED/COMPLETED）
     */
    private String status;

    /**
     * 建议原因
     */
    private String suggestionReason;

    /**
     * 备注
     */
    private String remark;

    /**
     * 审核人ID
     */
    private Long approvedBy;

    /**
     * 审核时间
     */
    private LocalDateTime approvedTime;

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
