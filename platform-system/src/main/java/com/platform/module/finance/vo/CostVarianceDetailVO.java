package com.platform.module.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成本差异详情VO
 * 
 * @author system
 * @date 2026-01-15
 */
@Data
@Schema(description = "成本差异详情")
public class CostVarianceDetailVO implements Serializable {

    @Schema(description = "产品编码")
    private String productCode;

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "仓库编码")
    private String warehouseCode;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "标准成本")
    private BigDecimal standardCost;

    @Schema(description = "实际成本")
    private BigDecimal actualCost;

    @Schema(description = "成本差异")
    private BigDecimal totalVariance;

    @Schema(description = "差异率(%)")
    private BigDecimal varianceRate;

    @Schema(description = "价格差异")
    private BigDecimal priceVariance;

    @Schema(description = "用量差异")
    private BigDecimal quantityVariance;

    @Schema(description = "效率差异")
    private BigDecimal efficiencyVariance;

    @Schema(description = "其他差异")
    private BigDecimal otherVariance;

    @Schema(description = "数量")
    private BigDecimal quantity;

    @Schema(description = "分析时间段-开始")
    private LocalDateTime periodStart;

    @Schema(description = "分析时间段-结束")
    private LocalDateTime periodEnd;

    @Schema(description = "差异说明")
    private String varianceExplanation;

    @Schema(description = "改进建议")
    private String improvementSuggestion;

    @Schema(description = "是否异常")
    private Boolean isAbnormal;

    @Schema(description = "异常阈值(%)")
    private BigDecimal abnormalThreshold;

    @Schema(description = "计算时间")
    private LocalDateTime calcTime;
}
