package com.platform.module.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 成本卷积详情VO
 *
 * @author platform
 * @since 2026-01-15
 */
@Data
@Schema(description = "成本卷积详情")
public class CostRollupDetailVO {

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;
    
    @Schema(description = "BOM编码")
    private String bomCode;
    
    @Schema(description = "数量")
    private BigDecimal quantity;
    
    @Schema(description = "层级")
    private Integer level;
    
    @Schema(description = "是否叶子节点")
    private Boolean isLeaf;

    @Schema(description = "材料成本")
    private BigDecimal materialCost;
    
    @Schema(description = "人工成本")
    private BigDecimal laborCost;
    
    @Schema(description = "制造费用")
    private BigDecimal overheadCost;

    @Schema(description = "总成本")
    private BigDecimal totalCost;

    @Schema(description = "单位成本")
    private BigDecimal unitCost;

    @Schema(description = "BOM层级深度")
    private Integer bomDepth;

    @Schema(description = "计算时间")
    private LocalDateTime calculationDate;
    
    @Schema(description = "子节点列表")
    private List<CostRollupDetailVO> children;

    @Schema(description = "成本树形结构")
    private List<CostNode> costTree;

    @Data
    @Schema(description = "成本节点")
    public static class CostNode {
        @Schema(description = "商品ID")
        private Long productId;

        @Schema(description = "商品编码")
        private String productCode;

        @Schema(description = "商品名称")
        private String productName;

        @Schema(description = "用量")
        private BigDecimal usageQty;

        @Schema(description = "单位")
        private String unit;

        @Schema(description = "单位成本")
        private BigDecimal unitCost;

        @Schema(description = "总成本")
        private BigDecimal totalCost;

        @Schema(description = "材料成本")
        private BigDecimal materialCost;

        @Schema(description = "人工成本")
        private BigDecimal laborCost;

        @Schema(description = "制造费用")
        private BigDecimal overheadCost;

        @Schema(description = "层级")
        private Integer depth;

        @Schema(description = "是否叶子节点")
        private Boolean isLeaf;

        @Schema(description = "子节点")
        private List<CostNode> children;
    }
}
