package com.platform.module.oms.stock.sync.dto;

import lombok.Data;

import java.util.List;

/**
 * 库存同步请求
 */
@Data
public class StockSyncRequest {

    /**
     * 平台编码
     */
    private String platformCode;

    /**
     * 同步类型: FULL全量, DELTA增量, MANUAL手动
     */
    private String syncType;

    /**
     * 商品ID列表（手动同步时使用）
     */
    private List<Long> productIds;

    /**
     * 是否强制同步（忽略上次同步时间）
     */
    private Boolean force = false;

    /**
     * 批次大小
     */
    private Integer batchSize = 100;
}
