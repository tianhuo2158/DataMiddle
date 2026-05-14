package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 库存成本分析VO
 *
 * @author platform
 * @since 2026-01-16
 */
@Data
@Schema(description = "库存成本分析结果")
public class StockCostAnalysisVO {

    @Schema(description = "总库存成本")
    private BigDecimal totalCost;

    @Schema(description = "总库存数量")
    private Integer totalQuantity;

    @Schema(description = "平均单位成本")
    private BigDecimal avgUnitCost;

    @Schema(description = "成本明细列表")
    private List<CostDetail> details;

    @Data
    @Schema(description = "成本明细")
    public static class CostDetail {
        
        @Schema(description = "维度名称(仓库/商品/类别)")
        private String dimensionName;
        
        @Schema(description = "维度编码")
        private String dimensionCode;
        
        @Schema(description = "库存数量")
        private Integer quantity;
        
        @Schema(description = "库存成本")
        private BigDecimal cost;
        
        @Schema(description = "成本占比(%)")
        private BigDecimal costRatio;
        
        @Schema(description = "平均单位成本")
        private BigDecimal avgUnitCost;
    }
}
