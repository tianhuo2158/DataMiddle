package com.platform.module.multiwarehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 库存寻源路由规则
 */
@Data
@TableName("tb_stock_routing_rule")
public class StockRoutingRule {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String ruleCode;
    private String ruleName;
    /** 发起寻源的仓库分类：FORWARD / VIRTUAL */
    private String sourceWarehouseCategory;
    /** NULL = 全部该类型仓库 */
    private Long sourceWarehouseId;
    private Long targetWarehouseId;
    private Integer priority;
    /** 触发阈值：可用库存<=此值时自动触发寻源 */
    private Integer triggerThreshold;
    /** 默认补货数量，NULL=自动计算 */
    private Integer replenishQty;
    /** 渠道标签 CAMPAIGN/CHANNEL/PRESALE/FESTIVAL */
    private String channelTag;
    /** 1=启用 0=禁用 */
    private Integer status;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
