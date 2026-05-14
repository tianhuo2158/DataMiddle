package com.platform.module.oms.stock.sync.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 库存推送单个结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockPushResult {

    /**
     * 平台编码
     */
    private String platformCode;

    /**
     * SKU编码
     */
    private String sku;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 消息
     */
    private String message;

    /**
     * 同步时间
     */
    private LocalDateTime syncTime;

    /**
     * 返回数据
     */
    private Object data;
}
