package com.platform.module.oms.stock.sync.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 库存查询单个结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockQueryResult {

    /**
     * 平台编码
     */
    private String platformCode;

    /**
     * SKU编码
     */
    private String sku;

    /**
     * 可用数量
     */
    private Integer availableQuantity;

    /**
     * 锁定数量
     */
    private Integer lockQuantity;

    /**
     * 同步时间
     */
    private LocalDateTime syncTime;
}
