package com.platform.module.multiwarehouse.vo;

import lombok.Data;

/**
 * 寻源结果 VO
 */
@Data
public class RoutingResultVO {
    private String logNo;
    private Long sourceWarehouseId;
    private String sourceWarehouseName;
    private Long targetWarehouseId;
    private String targetWarehouseName;
    private Long productId;
    private String productName;
    private Integer requestedQty;
    /** PENDING / AUTO_TRANSFER_CREATED / NO_STOCK / RULE_NOT_FOUND */
    private String status;
    private String transferNo;
    private String message;
}
