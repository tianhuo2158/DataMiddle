package com.platform.module.inventory.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存调整记录VO
 *
 * @author platform
 * @since 2026-01-13
 */
@Data
@Schema(description = "库存调整记录")
public class StockAdjustmentVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "调整单号")
    private String adjustmentNo;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "调整类型：IN-增加，OUT-减少")
    private String adjustmentType;

    @Schema(description = "调整类型名称")
    private String adjustmentTypeName;

    @Schema(description = "调整原因代码")
    private Integer reasonCode;

    @Schema(description = "调整原因名称")
    private String reasonName;

    @Schema(description = "原因说明")
    private String reasonDesc;

    @Schema(description = "调整前数量")
    private Integer beforeQuantity;

    @Schema(description = "调整数量")
    private Integer adjustQuantity;

    @Schema(description = "调整后数量")
    private Integer afterQuantity;

    @Schema(description = "单位成本")
    private BigDecimal unitCost;

    @Schema(description = "调整金额")
    private BigDecimal amount;

    @Schema(description = "调整人")
    private String adjustedBy;

    @Schema(description = "调整时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime adjustedTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
