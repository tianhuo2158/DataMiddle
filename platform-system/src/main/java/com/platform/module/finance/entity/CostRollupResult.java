package com.platform.module.finance.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成本卷积计算结果实体类
 *
 * @author platform
 * @since 2026-01-15
 */
@Data
@TableName("cost_rollup_result")
@Schema(description = "成本卷积计算结果")
public class CostRollupResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "成品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "BOM编码")
    private String bomCode;
    
    @Schema(description = "法人主体编码")
    private String legalEntityCode;

    @Schema(description = "原料总成本")
    private BigDecimal totalMaterialCost;

    @Schema(description = "人工总成本")
    private BigDecimal totalLaborCost;

    @Schema(description = "制造费用总成本")
    private BigDecimal totalOverheadCost;

    @Schema(description = "总成本")
    private BigDecimal totalCost;

    @Schema(description = "单位成本")
    private BigDecimal unitCost;

    @Schema(description = "计算时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime calcTime;
    
    @Schema(description = "计算明细JSON")
    private String calcDetail;

    @Schema(description = "计算类型 1-标准成本 2-实际成本")
    private Integer calculationType;

    @Schema(description = "BOM层级深度")
    private Integer bomDepth;

    @Schema(description = "是否最新 1-是 0-否")
    private Integer isLatest;

    @Schema(description = "成本明细JSON")
    private String costDetailJson;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
