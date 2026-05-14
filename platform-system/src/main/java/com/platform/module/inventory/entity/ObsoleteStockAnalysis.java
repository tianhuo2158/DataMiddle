package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 呆滞库存分析实体
 *
 * @author platform
 * @since 2026-02-11
 */
@Data
@TableName("obsolete_stock_analysis")
public class ObsoleteStockAnalysis {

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
     * 库存价值
     */
    private BigDecimal stockValue;

    /**
     * 最后销售日期
     */
    private LocalDateTime lastSaleDate;

    /**
     * 无销售天数
     */
    private Integer daysNoSales;

    /**
     * 近30天销量
     */
    private Integer last30DaysSales;

    /**
     * 近60天销量
     */
    private Integer last60DaysSales;

    /**
     * 近90天销量
     */
    private Integer last90DaysSales;

    /**
     * 呆滞等级（SEVERE/HIGH/MEDIUM/LOW/NORMAL）
     */
    private String obsoleteLevel;

    /**
     * 呆滞原因
     */
    private String obsoleteReason;

    /**
     * 处置建议
     */
    private String disposalSuggestion;

    /**
     * 预计损失金额
     */
    private BigDecimal estimatedLoss;

    /**
     * 状态（PENDING/PROCESSING/COMPLETED）
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 分析日期
     */
    private LocalDate analysisDate;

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
