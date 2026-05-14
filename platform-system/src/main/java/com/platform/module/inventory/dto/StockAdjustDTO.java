package com.platform.module.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 库存调整请求DTO
 *
 * @author platform
 * @since 2026-01-13
 */
@Data
@Schema(description = "库存调整请求")
public class StockAdjustDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "仓库ID", required = true)
    private Long warehouseId;

    @Schema(description = "商品ID", required = true)
    private Long productId;

    @Schema(description = "批次号（如果按批次管理）")
    private String batchNo;

    @Schema(description = "法人主体ID", required = true)
    private Long legalEntityId;

    @Schema(description = "调整类型：IN-增加，OUT-减少", required = true, example = "IN")
    private String adjustmentType;

    @Schema(description = "调整数量（正数）", required = true, example = "100")
    private Integer adjustQuantity;

    @Schema(description = "调整原因代码：1-盘盈 2-盘亏 3-损耗报废 4-质量问题 5-系统调整 99-其他", required = true, example = "1")
    private Integer reasonCode;

    @Schema(description = "原因详细说明", example = "盘点发现多出100件")
    private String reasonDesc;

    @Schema(description = "单位成本（用于计算调整金额）", example = "10.50")
    private BigDecimal unitCost;

    @Schema(description = "调整人", required = true, example = "admin")
    private String adjustedBy;

    @Schema(description = "备注")
    private String remark;
}
