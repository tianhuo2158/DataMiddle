package com.platform.module.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 批次出库明细
 *
 * @author platform
 * @since 2026-01-07
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "批次出库明细")
public class BatchOutboundDetail {

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "出库数量")
    private BigDecimal quantity;

    @Schema(description = "单位成本")
    private BigDecimal unitCost;

    public BatchOutboundDetail(String batchNo, BigDecimal quantity) {
        this.batchNo = batchNo;
        this.quantity = quantity;
    }
}
