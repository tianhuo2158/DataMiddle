package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存实体类
 *
 * @author platform
 * @since 2026-01-09
 */
@Data
@TableName("inv_inventory_batch")
public class Inventory implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 仓库ID */
    @TableField("warehouse_id")
    private Long warehouseId;

    /** 商品ID */
    @TableField("product_id")
    private Long productId;

    /** 批次号 */
    @TableField("batch_no")
    private String batchNo;

    /** 库存数量 */
    @TableField("quantity")
    private BigDecimal quantity;

    /** 单位 */
    @TableField("unit")
    private String unit;

    /** 创建时间 */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
