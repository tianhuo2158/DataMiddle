package com.platform.module.presale.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("virtual_warehouse_quota")
public class VirtualWarehouseQuota {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long warehouseId;
    private Long productId;
    private Long activityId;
    private String activityType;

    private Integer totalQuota;
    private Integer reservedQty;
    private Integer confirmedQty;
    private Integer releasedQty;

    private Long physicalWarehouseId;
    private Integer physicalStockLocked;

    private LocalDateTime quotaStartTime;
    private LocalDateTime quotaEndTime;

    @TableLogic
    private Integer isDeleted;
    @Version
    private Integer version;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 计算可用配额（非DB字段，用transient防止MyBatis映射） */
    public int getAvailableQuota() {
        int total = totalQuota != null ? totalQuota : 0;
        int reserved = reservedQty != null ? reservedQty : 0;
        int confirmed = confirmedQty != null ? confirmedQty : 0;
        return Math.max(0, total - reserved - confirmed);
    }
}
