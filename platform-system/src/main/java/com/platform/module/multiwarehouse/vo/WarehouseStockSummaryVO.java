package com.platform.module.multiwarehouse.vo;

import lombok.Data;

/**
 * 仓库库存概览 VO（用于多仓总览卡片）
 */
@Data
public class WarehouseStockSummaryVO {
    private Long id;
    private String warehouseCode;
    private String warehouseName;
    private String warehouseCategory;
    private String city;
    private Integer priority;
    /** 商品SKU数量 */
    private Integer skuCount;
    private Long totalQty;
    private Long availableQty;
    private Long lockedQty;
    private Long inTransitQty;
    private Long presaleQty;
    private Long transferableQty;
}
