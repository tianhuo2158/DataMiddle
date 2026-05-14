package com.platform.module.gift.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 赠品配额分配实体类
 */
@Data
@TableName("tb_gift_quota_allocation")
public class GiftQuotaAllocation implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 分配单号 */
    private String allocCode;

    /** 虚拟仓/实体仓ID */
    private Long warehouseId;
    private String warehouseName;
    private String warehouseCategory;

    /** 赠品商品 */
    private Long productId;
    private String productCode;
    private String productName;

    /** 关联活动 */
    private Long activityId;
    private String activityType;
    private String channelTag;

    /** 配额数量 */
    private Integer totalQuota;
    private Integer usedQty;
    private Integer reservedQty;

    /** 实物仓锁定 */
    private Long physicalWarehouseId;
    private Integer physicalLockedQty;

    /** 成本 */
    private String costCenter;
    private BigDecimal costPerUnit;

    /** 有效期 */
    private LocalDateTime quotaStartTime;
    private LocalDateTime quotaEndTime;

    /** 状态: 0-停用 1-启用 2-已耗尽 3-已过期 */
    private Integer status;

    private String remark;
    private String createBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;

    /** 可用配额（计算字段，available_qty GENERATED COLUMN） */
    @TableField(exist = false)
    private Integer availableQty;

    public int getAvailableQtyCalc() {
        int total = totalQuota != null ? totalQuota : 0;
        int used = usedQty != null ? usedQty : 0;
        int reserved = reservedQty != null ? reservedQty : 0;
        return Math.max(0, total - used - reserved);
    }
}
