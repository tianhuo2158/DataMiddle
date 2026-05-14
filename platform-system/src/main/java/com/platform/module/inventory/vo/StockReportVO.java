package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 库存报表视图对象
 *
 * @author platform
 * @since 2026-01-09
 */
@Data
@Schema(description = "库存报表")
public class StockReportVO {

    @Schema(description = "报表日期")
    private LocalDateTime reportDate;

    @Schema(description = "报表类型: 1-日报 2-周报 3-月报")
    private Integer reportType;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "法人主体名称")
    private String legalEntityName;

    // ========== 库存概况 ==========
    @Schema(description = "商品种类数")
    private Integer productCount;

    @Schema(description = "总库存数量")
    private BigDecimal totalQuantity;

    @Schema(description = "可用库存数量")
    private BigDecimal availableQuantity;

    @Schema(description = "锁定库存数量")
    private BigDecimal lockedQuantity;

    @Schema(description = "在途库存数量")
    private BigDecimal inTransitQuantity;

    @Schema(description = "库存总金额")
    private BigDecimal totalAmount;

    // ========== 入库统计 ==========
    @Schema(description = "入库商品种类数")
    private Integer inboundProductCount;

    @Schema(description = "入库总数量")
    private BigDecimal inboundQuantity;

    @Schema(description = "入库总金额")
    private BigDecimal inboundAmount;

    // ========== 出库统计 ==========
    @Schema(description = "出库商品种类数")
    private Integer outboundProductCount;

    @Schema(description = "出库总数量")
    private BigDecimal outboundQuantity;

    @Schema(description = "出库总金额")
    private BigDecimal outboundAmount;

    // ========== 预警统计 ==========
    @Schema(description = "低于最小库存商品数")
    private Integer lowStockCount;

    @Schema(description = "超过最大库存商品数")
    private Integer highStockCount;

    @Schema(description = "即将过期批次数")
    private Integer expiringBatchCount;

    @Schema(description = "已过期批次数")
    private Integer expiredBatchCount;

    // ========== 库龄分析 ==========
    @Schema(description = "库龄分布")
    private List<StockAgeDistribution> ageDistribution;

    /**
     * 库龄分布
     */
    @Data
    @Schema(description = "库龄分布")
    public static class StockAgeDistribution {
        @Schema(description = "库龄范围: 0-7天、8-15天、16-30天、31-60天、60天以上")
        private String ageRange;

        @Schema(description = "商品种类数")
        private Integer productCount;

        @Schema(description = "库存数量")
        private BigDecimal quantity;

        @Schema(description = "库存金额")
        private BigDecimal amount;

        @Schema(description = "占比(%)")
        private BigDecimal percentage;
    }

    // ========== 周转分析 ==========
    @Schema(description = "平均库存周转天数")
    private BigDecimal avgTurnoverDays;

    @Schema(description = "库存周转率")
    private BigDecimal turnoverRate;
}
