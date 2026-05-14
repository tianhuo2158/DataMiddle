package com.platform.module.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 交易流水汇总统计VO
 *
 * @author platform
 * @since 2026-03-27
 */
@Data
@Schema(description = "交易流水汇总统计")
public class TransactionSummaryVO {

    @Schema(description = "今日交易金额")
    private BigDecimal todayAmount;

    @Schema(description = "今日交易笔数")
    private Integer todayCount;

    @Schema(description = "本月交易金额")
    private BigDecimal monthAmount;

    @Schema(description = "本月交易笔数")
    private Integer monthCount;

    @Schema(description = "待支付金额")
    private BigDecimal pendingAmount;

    @Schema(description = "待支付笔数")
    private Integer pendingCount;

    @Schema(description = "已退款金额")
    private BigDecimal refundedAmount;

    @Schema(description = "已退款笔数")
    private Integer refundedCount;

    @Schema(description = "各渠道金额分布")
    private List<Map<String, Object>> channelDistribution;

    @Schema(description = "各来源类型金额分布")
    private List<Map<String, Object>> sourceTypeDistribution;

    @Schema(description = "近7天每日交易趋势")
    private List<Map<String, Object>> dailyTrend;
}
