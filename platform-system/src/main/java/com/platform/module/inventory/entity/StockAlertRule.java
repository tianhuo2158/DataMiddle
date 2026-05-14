package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存预警规则实体
 *
 * @author platform
 * @since 2026-02-12
 */
@Data
@TableName("stock_alert_rule")
public class StockAlertRule {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 规则类型（LOW_STOCK/HIGH_STOCK/OBSOLETE/EXPIRING）
     */
    private String ruleType;

    /**
     * 预警级别（URGENT/HIGH/NORMAL/LOW）
     */
    private String alertLevel;

    /**
     * 生效范围（GLOBAL/WAREHOUSE/PRODUCT）
     */
    private String scope;

    /**
     * 仓库ID（scope=WAREHOUSE时必填）
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余）
     */
    private String warehouseName;

    /**
     * 商品ID（scope=PRODUCT时必填）
     */
    private Long productId;

    /**
     * 商品名称（冗余）
     */
    private String productName;

    /**
     * 最小阈值
     */
    private BigDecimal minThreshold;

    /**
     * 最大阈值
     */
    private BigDecimal maxThreshold;

    /**
     * 通知渠道（EMAIL/SMS/SYSTEM/ALL）多个用逗号分隔
     */
    private String notifyChannels;

    /**
     * 通知接收人（用户ID列表，逗号分隔）
     */
    private String notifyReceivers;

    /**
     * 检查频率（分钟）
     */
    private Integer checkInterval;

    /**
     * 是否启用（0-禁用 1-启用）
     */
    private Integer enabled;

    /**
     * 生效时间
     */
    private LocalDateTime effectiveTime;

    /**
     * 失效时间
     */
    private LocalDateTime expiryTime;

    /**
     * 规则描述
     */
    private String description;

    /**
     * 创建人ID
     */
    private Long createBy;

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
