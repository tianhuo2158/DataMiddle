package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存预警日志实体
 *
 * @author platform
 * @since 2026-02-12
 */
@Data
@TableName("stock_alert_log")
public class StockAlertLog {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 预警规则ID
     */
    private Long ruleId;

    /**
     * 规则名称（冗余）
     */
    private String ruleName;

    /**
     * 预警类型（LOW_STOCK/HIGH_STOCK/OBSOLETE/EXPIRING）
     */
    private String alertType;

    /**
     * 预警级别（URGENT/HIGH/NORMAL/LOW）
     */
    private String alertLevel;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余）
     */
    private String warehouseName;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名称（冗余）
     */
    private String productName;

    /**
     * 当前库存数量
     */
    private Integer currentStock;

    /**
     * 安全库存数量
     */
    private Integer safetyStock;

    /**
     * 预警阈值
     */
    private BigDecimal thresholdValue;

    /**
     * 实际值
     */
    private BigDecimal actualValue;

    /**
     * 偏差值
     */
    private BigDecimal deviationValue;

    /**
     * 偏差百分比
     */
    private BigDecimal deviationPercent;

    /**
     * 预警时间
     */
    private LocalDateTime alertTime;

    /**
     * 预警消息
     */
    private String alertMessage;

    /**
     * 处理状态（PENDING/CONFIRMED/PROCESSING/RESOLVED/IGNORED）
     */
    private String status;

    /**
     * 确认人ID
     */
    private Long confirmedBy;

    /**
     * 确认时间
     */
    private LocalDateTime confirmedTime;

    /**
     * 处理人ID
     */
    private Long handledBy;

    /**
     * 处理时间
     */
    private LocalDateTime handledTime;

    /**
     * 处理方式（REPLENISH/TRANSFER/ADJUST/IGNORE）
     */
    private String handleMethod;

    /**
     * 处理结果描述
     */
    private String handleResult;

    /**
     * 关闭人ID
     */
    private Long closedBy;

    /**
     * 关闭时间
     */
    private LocalDateTime closedTime;

    /**
     * 关闭原因
     */
    private String closeReason;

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
