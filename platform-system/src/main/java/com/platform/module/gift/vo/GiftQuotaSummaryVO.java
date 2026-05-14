package com.platform.module.gift.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 赠品配额汇总VO（前端展示用）
 */
@Data
public class GiftQuotaSummaryVO {

    /** 渠道/活动类型 */
    private String channelTag;
    private String activityType;
    private String channelLabel;

    /** 配额汇总 */
    private Integer totalQuota;
    private Integer usedQty;
    private Integer reservedQty;
    private Integer availableQty;

    /** 使用率（百分比） */
    private BigDecimal usageRate;

    /** 预警级别: NORMAL / WARNING(>80%) / CRITICAL(>95%) */
    private String alertLevel;

    /** 赠品明细 */
    private List<GiftItemVO> items;

    /** 最近扣减记录 */
    private List<Map<String, Object>> recentLogs;

    @Data
    public static class GiftItemVO {
        private Long allocId;
        private String allocCode;
        private Long productId;
        private String productCode;
        private String productName;
        private String warehouseName;
        private Integer totalQuota;
        private Integer usedQty;
        private Integer reservedQty;
        private Integer availableQty;
        private BigDecimal usageRate;
        private String alertLevel;
        private BigDecimal costPerUnit;
        private String costCenter;
        private LocalDateTime quotaEndTime;
        private Integer status;
    }
}
