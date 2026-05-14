package com.platform.module.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 加权平均成本DTO
 * 
 * @author system
 * @date 2026-01-15
 */
@Data
@Schema(description = "加权平均成本")
public class WeightedAverageCostDTO implements Serializable {

    @Schema(description = "产品编码")
    private String productCode;

    @Schema(description = "产品名称")
    private String productName;

    @Schema(description = "仓库编码")
    private String warehouseCode;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "法人编码")
    private String legalEntityCode;

    @Schema(description = "期初库存数量")
    private BigDecimal beginningQuantity;

    @Schema(description = "期初库存金额")
    private BigDecimal beginningAmount;

    @Schema(description = "期初单位成本")
    private BigDecimal beginningUnitCost;

    @Schema(description = "本期入库数量")
    private BigDecimal inboundQuantity;

    @Schema(description = "本期入库金额")
    private BigDecimal inboundAmount;

    @Schema(description = "本期出库数量")
    private BigDecimal outboundQuantity;

    @Schema(description = "本期出库金额")
    private BigDecimal outboundAmount;

    @Schema(description = "当前库存数量")
    private BigDecimal currentQuantity;

    @Schema(description = "当前库存金额")
    private BigDecimal currentAmount;

    @Schema(description = "加权平均单位成本")
    private BigDecimal weightedAverageCost;

    @Schema(description = "计算时间")
    private LocalDateTime calcTime;

    @Schema(description = "备注")
    private String remark;
}
