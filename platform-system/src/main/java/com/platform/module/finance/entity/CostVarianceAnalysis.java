package com.platform.module.finance.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成本差异分析实体类
 *
 * @author platform
 * @since 2026-01-15
 */
@Data
@TableName("cost_variance_analysis")
@Schema(description = "成本差异分析")
public class CostVarianceAnalysis implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;
    
    @Schema(description = "仓库编码")
    private String warehouseCode;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;
    
    @Schema(description = "法人主体编码")
    private String legalEntityCode;
    
    @Schema(description = "差异类型")
    private String varianceType;

    @Schema(description = "分析期间 YYYY-MM")
    private String analysisPeriod;

    // 标准成本
    @Schema(description = "标准成本")
    private BigDecimal standardCost;
    
    @Schema(description = "标准总成本")
    private BigDecimal standardTotalCost;

    @Schema(description = "标准材料成本")
    private BigDecimal standardMaterialCost;

    @Schema(description = "标准人工成本")
    private BigDecimal standardLaborCost;

    @Schema(description = "标准制造费用")
    private BigDecimal standardOverheadCost;

    // 实际成本
    @Schema(description = "实际成本")
    private BigDecimal actualCost;
    
    @Schema(description = "实际总成本")
    private BigDecimal actualTotalCost;

    @Schema(description = "实际材料成本")
    private BigDecimal actualMaterialCost;

    @Schema(description = "实际人工成本")
    private BigDecimal actualLaborCost;

    @Schema(description = "实际制造费用")
    private BigDecimal actualOverheadCost;

    // 差异
    @Schema(description = "差异金额")
    private BigDecimal varianceAmount;
    
    @Schema(description = "总差异")
    private BigDecimal totalVariance;

    @Schema(description = "材料差异")
    private BigDecimal materialVariance;

    @Schema(description = "人工差异")
    private BigDecimal laborVariance;
    
    @Schema(description = "价格差异")
    private BigDecimal priceVariance;
    
    @Schema(description="用量差异")
    private BigDecimal quantityVariance;
    
    @Schema(description = "效率差异")
    private BigDecimal efficiencyVariance;

    @Schema(description = "制造费用差异")
    private BigDecimal overheadVariance;

    @Schema(description = "差异率 (%)")
    private BigDecimal varianceRate;

    @Schema(description = "差异原因")
    private String varianceReason;
    
    @Schema(description = "其他差异")
    private BigDecimal otherVariance;
    
    @Schema(description = "数量")
    private BigDecimal quantity;
    
    @Schema(description = "期间开始时间")
    private LocalDateTime periodStart;
    
    @Schema(description = "期间结束时间")
    private LocalDateTime periodEnd;
    
    @Schema(description = "分析时间")
    private LocalDateTime analysisTime;
    
    @Schema(description = "差异说明")
    private String varianceExplanation;
    
    @Schema(description = "改进建议")
    private String improvementSuggestion;
    
    @Schema(description = "是否异常: 0-正常 1-异常")
    private Integer isAbnormal;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
