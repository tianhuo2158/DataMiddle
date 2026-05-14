package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存调整记录实体
 *
 * @author platform
 * @since 2026-01-13
 */
@Data
@TableName("stock_adjustment_record")
public class StockAdjustmentRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 调整单号
     */
    @TableField("adjustment_no")
    private String adjustmentNo;

    /**
     * 仓库ID
     */
    @TableField("warehouse_id")
    private Long warehouseId;

    /**
     * 仓库名称
     */
    @TableField("warehouse_name")
    private String warehouseName;

    /**
     * 商品ID
     */
    @TableField("product_id")
    private Long productId;

    /**
     * 商品编码
     */
    @TableField("product_code")
    private String productCode;

    /**
     * 商品名称
     */
    @TableField("product_name")
    private String productName;

    /**
     * 批次号（如果按批次管理）
     */
    @TableField("batch_no")
    private String batchNo;

    /**
     * 法人主体ID
     */
    @TableField("legal_entity_id")
    private Long legalEntityId;

    /**
     * 调整类型：IN-增加，OUT-减少
     */
    @TableField("adjustment_type")
    private String adjustmentType;

    /**
     * 调整原因：1-盘盈补录 2-盘亏补录 3-损耗报废 4-质量问题 5-系统调整 99-其他
     */
    @TableField("reason_code")
    private Integer reasonCode;

    /**
     * 原因说明
     */
    @TableField("reason_desc")
    private String reasonDesc;

    /**
     * 调整前数量
     */
    @TableField("before_quantity")
    private Integer beforeQuantity;

    /**
     * 调整数量（正数表示增加，负数表示减少）
     */
    @TableField("adjust_quantity")
    private Integer adjustQuantity;

    /**
     * 调整后数量
     */
    @TableField("after_quantity")
    private Integer afterQuantity;

    /**
     * 单位成本
     */
    @TableField("unit_cost")
    private BigDecimal unitCost;

    /**
     * 调整金额（调整数量 * 单位成本）
     */
    @TableField("amount")
    private BigDecimal amount;

    /**
     * 调整人
     */
    @TableField("adjusted_by")
    private String adjustedBy;

    /**
     * 调整时间
     */
    @TableField("adjusted_time")
    private LocalDateTime adjustedTime;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;
}
