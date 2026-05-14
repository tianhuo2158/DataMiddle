package com.platform.module.multiwarehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 库存寻源执行日志
 */
@Data
@TableName("tb_stock_routing_log")
public class StockRoutingLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String logNo;
    private Long ruleId;
    /** AUTO / MANUAL / ORDER */
    private String triggerType;
    private String triggerSource;

    private Long sourceWarehouseId;
    private String sourceWarehouseName;
    private Long targetWarehouseId;
    private String targetWarehouseName;
    private Long productId;
    private String productCode;
    private String productName;

    private Integer requestedQty;
    private Integer approvedQty;
    /** PENDING / APPROVED / TRANSFER_CREATED / COMPLETED / REJECTED */
    private String status;

    private Long transferId;
    private String transferNo;
    private String remark;
    private String operator;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
