package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 安全库存动态调整记录实体
 *
 * @author platform
 * @since 2026-02-11
 */
@Data
@TableName("safety_stock_adjustment_log")
public class SafetyStockAdjustmentLog {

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
     * 调整前安全库存
     */
    private Integer oldSafetyStock;

    /**
     * 调整后安全库存
     */
    private Integer newSafetyStock;

    /**
     * 调整数量
     */
    private Integer adjustmentQty;

    /**
     * 调整前补货点
     */
    private Integer oldReorderPoint;

    /**
     * 调整后补货点
     */
    private Integer newReorderPoint;

    /**
     * 调整原因
     */
    private String adjustmentReason;

    /**
     * 销售趋势（RISING/STABLE/FALLING）
     */
    private String salesTrend;

    /**
     * 日均销量
     */
    private BigDecimal dailySalesAvg;

    /**
     * 销量波动率
     */
    private BigDecimal salesVolatility;

    /**
     * 调整方式（AUTO/MANUAL）
     */
    private String adjustmentType;

    /**
     * 调整规则
     */
    private String adjustmentRule;

    /**
     * 调整人ID
     */
    private Long adjustedBy;

    /**
     * 调整时间
     */
    private LocalDateTime adjustmentTime;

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
