package com.platform.module.multiwarehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 多仓库存聚合快照
 */
@Data
@TableName("tb_warehouse_stock_view")
public class WarehouseStockView {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long warehouseId;
    private String warehouseName;
    /** PHYSICAL / FORWARD / VIRTUAL / MAIN */
    private String warehouseCategory;
    private Long productId;
    private String productCode;
    private String productName;

    private Integer totalQty;
    private Integer availableQty;
    private Integer lockedQty;
    private Integer inTransitQty;
    /** 预售占用量 */
    private Integer presaleQty;
    /** 可调拨数量（数据库生成列）*/
    @TableField(value = "transferable_qty", insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private Integer transferableQty;
    /** 补货触发阈值 */
    private Integer replenishThreshold;

    private LocalDateTime lastInTime;
    private LocalDateTime lastOutTime;
    private Long legalEntityId;
    private LocalDateTime updateTime;
}
