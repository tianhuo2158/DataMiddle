package com.platform.module.presale.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 虚拟仓（逻辑配额容器，与物理仓解耦）
 * 每次预售活动绑定一个或多个虚拟仓，实现配额隔离
 */
@Data
@TableName("virtual_warehouse")
public class VirtualWarehouse {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 仓库编码（唯一，如VW-618-2026） */
    private String warehouseCode;

    /** 仓库名称 */
    private String warehouseName;

    /** 仓库类型：PRESALE=预售专用, SECKILL=秒杀专用, GENERAL=通用 */
    private String warehouseType;

    /** 关联物理仓ID（来自inventory模块，0表示不绑定物理仓） */
    private Long physicalWarehouseId;

    /** 配额告警阈值（低于此值触发告警，0=不告警） */
    private Integer alertThreshold;

    /** 总容量上限（0=不限） */
    private Integer maxCapacity;

    /** 状态：ACTIVE=启用 INACTIVE=停用 ARCHIVED=归档 */
    private String status;

    /** 负责人（运营) */
    private String manager;

    /** 备注 */
    private String remark;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
