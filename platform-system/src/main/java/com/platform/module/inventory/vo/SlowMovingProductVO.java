package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 滞销商品分析VO
 *
 * @author platform
 * @since 2026-01-16
 */
@Data
@Schema(description = "滞销商品分析结果")
public class SlowMovingProductVO {

    @Schema(description = "滞销商品总数")
    private Integer totalCount;

    @Schema(description = "滞销库存总数量")
    private Integer totalQuantity;

    @Schema(description = "滞销库存总成本")
    private BigDecimal totalCost;

    @Schema(description = "滞销商品明细列表")
    private List<SlowMovingDetail> details;

    @Data
    @Schema(description = "滞销商品明细")
    public static class SlowMovingDetail {
        
        @Schema(description = "商品编码")
        private String productCode;
        
        @Schema(description = "商品名称")
        private String productName;
        
        @Schema(description = "仓库编码")
        private String warehouseCode;
        
        @Schema(description = "仓库名称")
        private String warehouseName;
        
        @Schema(description = "当前库存数量")
        private Integer quantity;
        
        @Schema(description = "库存成本")
        private BigDecimal cost;
        
        @Schema(description = "最后出库时间")
        private LocalDateTime lastOutboundTime;
        
        @Schema(description = "滞销天数")
        private Integer slowMovingDays;
        
        @Schema(description = "处理建议")
        private String suggestion;
        
        @Schema(description = "风险等级: LOW-低, MEDIUM-中, HIGH-高")
        private String riskLevel;
    }
}
