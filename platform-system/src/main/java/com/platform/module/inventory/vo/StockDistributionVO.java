package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

/**
 * 库存分布分析VO
 *
 * @author platform
 * @since 2026-01-16
 */
@Data
@Schema(description = "库存分布分析结果")
public class StockDistributionVO {

    @Schema(description = "总库存数量")
    private Integer totalQuantity;

    @Schema(description = "仓库数量")
    private Integer warehouseCount;

    @Schema(description = "商品种类数")
    private Integer productCount;

    @Schema(description = "分布明细列表")
    private List<DistributionDetail> details;

    @Data
    @Schema(description = "分布明细")
    public static class DistributionDetail {
        
        @Schema(description = "维度名称(仓库/商品/类别)")
        private String dimensionName;
        
        @Schema(description = "维度编码")
        private String dimensionCode;
        
        @Schema(description = "库存数量")
        private Integer quantity;
        
        @Schema(description = "数量占比(%)")
        private Double quantityRatio;
        
        @Schema(description = "可用库存")
        private Integer availableQty;
        
        @Schema(description = "锁定库存")
        private Integer lockedQty;
        
        @Schema(description = "在途库存")
        private Integer inTransitQty;
    }
}
