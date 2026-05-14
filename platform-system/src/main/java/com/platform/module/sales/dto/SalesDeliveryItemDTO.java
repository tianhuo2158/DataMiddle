package com.platform.module.sales.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 销售出库明细DTO
 *
 * @author system
 * @since 2026-01-26
 */
@Data
@Schema(description = "销售出库明细DTO")
public class SalesDeliveryItemDTO {

    @Schema(description = "主键ID(更新时需要)")
    private Long id;

    @NotNull(message = "订单明细ID不能为空")
    @Schema(description = "销售订单明细ID", required = true)
    private Long orderItemId;

    @NotNull(message = "商品ID不能为空")
    @Schema(description = "商品ID", required = true)
    private Long productId;

    @NotNull(message = "出库数量不能为空")
    @Schema(description = "出库数量", required = true, example = "100")
    private Integer quantity;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "备注")
    private String remark;
}
