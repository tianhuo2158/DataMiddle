package com.platform.module.oms.stock.sync.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 平台库存状态
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlatformStockStatus {

    /**
     * 平台编码
     */
    private String platformCode;

    /**
     * 平台名称
     */
    private String platformName;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 同步模式
     */
    private String syncMode;

    /**
     * 商品映射总数
     */
    private Integer totalMappings;

    /**
     * 活跃映射数
     */
    private Integer activeMappings;

    /**
     * 最后同步时间
     */
    private LocalDateTime lastSyncTime;

    /**
     * 今日同步次数
     */
    private Integer todaySyncCount;

    /**
     * 今日成功次数
     */
    private Integer todaySuccessCount;

    /**
     * 今日失败次数
     */
    private Integer todayFailedCount;
}
