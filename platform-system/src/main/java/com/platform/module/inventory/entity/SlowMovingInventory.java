package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 滞销商品实体
 *
 * @author platform
 * @since 2026-02-13
 */
@Data
@TableName("slow_moving_inventory")
public class SlowMovingInventory {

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
     * 检测日期
     */
    private LocalDate detectionDate;

    /**
     * 当前库存
     */
    private Integer currentStock;

    /**
     * 无销售天数
     */
    private Integer noSalesDays;

    /**
     * 最后销售日期
     */
    private LocalDate lastSaleDate;

    /**
     * 库存金额
     */
    private BigDecimal stockAmount;

    /**
     * 占用资金
     */
    private BigDecimal occupiedCapital;

    /**
     * 风险等级
     */
    private String riskLevel;

    /**
     * 处理建议
     */
    private String handlingSuggestion;

    /**
     * 处理状态
     */
    private String handlingStatus;

    /**
     * 处理动作
     */
    private String handlingAction;

    /**
     * 处理结果
     */
    private String handlingResult;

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
