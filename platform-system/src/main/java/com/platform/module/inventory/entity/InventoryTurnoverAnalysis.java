package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 库存周转率分析实体
 *
 * @author platform
 * @since 2026-02-11
 */
@Data
@TableName("inventory_turnover_analysis")
public class InventoryTurnoverAnalysis {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 商品ID（为NULL表示整体周转率）
     */
    private Long productId;

    /**
     * 商品名称（冗余）
     */
    private String productName;

    /**
     * 仓库ID（为NULL表示全部仓库）
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余）
     */
    private String warehouseName;

    /**
     * 分析周期（DAILY/WEEKLY/MONTHLY/QUARTERLY/YEARLY）
     */
    private String analysisPeriod;

    /**
     * 周期开始日期
     */
    private LocalDate periodStartDate;

    /**
     * 周期结束日期
     */
    private LocalDate periodEndDate;

    /**
     * 平均库存量
     */
    private BigDecimal avgStock;

    /**
     * 平均库存价值
     */
    private BigDecimal avgStockValue;

    /**
     * 总销量
     */
    private Integer totalSalesQty;

    /**
     * 总销售额
     */
    private BigDecimal totalSalesValue;

    /**
     * 周转率（次数）
     */
    private BigDecimal turnoverRate;

    /**
     * 周转天数
     */
    private BigDecimal turnoverDays;

    /**
     * 周转率评级（EXCELLENT/GOOD/AVERAGE/POOR）
     */
    private String turnoverRating;

    /**
     * 评级原因
     */
    private String ratingReason;

    /**
     * 优化建议
     */
    private String optimizationSuggestion;

    /**
     * 备注
     */
    private String remark;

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
