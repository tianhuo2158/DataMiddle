package com.platform.module.oms.stock.sync.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 库存同步结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockSyncResult {

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 平台编码
     */
    private String platformCode;

    /**
     * 同步类型
     */
    private String syncType;

    /**
     * 总数量
     */
    private Integer totalCount;

    /**
     * 成功数量
     */
    private Integer successCount;

    /**
     * 失败数量
     */
    private Integer failedCount;

    /**
     * 跳过数量
     */
    private Integer skippedCount;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 耗时(毫秒)
     */
    private Long durationMs;

    /**
     * 失败详情
     */
    private List<FailedItem> failedItems;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FailedItem {
        private Long productId;
        private String productSku;
        private String errorMessage;
    }
}
