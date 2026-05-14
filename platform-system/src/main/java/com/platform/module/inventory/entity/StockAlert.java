package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存预警记录实体
 *
 * @author platform
 * @since 2026-01-09
 */
@Data
@TableName("inv_stock_alert")
public class StockAlert {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 仓库编码
     */
    @TableField("warehouse_code")
    private String warehouseCode;

    /**
     * 商品编码
     */
    @TableField("product_code")
    private String productCode;

    /**
     * 批次号
     */
    @TableField("batch_no")
    private String batchNo;

    /**
     * 预警类型: LOW_STOCK-低库存, ZERO_STOCK-零库存, EXPIRING-即将过期, OVERAGED-库龄超长
     */
    @TableField("alert_type")
    private String alertType;

    /**
     * 预警级别: HIGH-高, MEDIUM-中, LOW-低
     */
    @TableField("alert_level")
    private String alertLevel;

    /**
     * 当前数量
     */
    @TableField("current_quantity")
    private BigDecimal currentQuantity;

    /**
     * 阈值数量
     */
    @TableField("threshold_quantity")
    private BigDecimal thresholdQuantity;

    /**
     * 预警消息
     */
    @TableField("alert_message")
    private String alertMessage;

    /**
     * 处理状态: 0-未处理, 1-已处理, 2-已过期
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField("created_time")
    private LocalDateTime createdTime;

    /**
     * 处理时间
     */
    @TableField("handled_time")
    private LocalDateTime handledTime;

    /**
     * 处理人
     */
    @TableField("handled_by")
    private String handledBy;

    /**
     * 处理备注
     */
    @TableField("handle_remark")
    private String handleRemark;
}
