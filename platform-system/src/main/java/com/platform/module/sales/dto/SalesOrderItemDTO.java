package com.platform.module.sales.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * 销售订单明细DTO
 *
 * @author platform
 * @since 2026-01-04
 */
@Data
@Schema(description = "销售订单明细DTO")
public class SalesOrderItemDTO {

    @Schema(description = "主键ID")
    private Long id;

    @NotNull(message = "商品ID不能为空")
    @Schema(description = "商品ID", required = true)
    private Long productId;

    @NotNull(message = "销售数量不能为空")
    @Min(value = 1, message = "销售数量必须大于0")
    @Schema(description = "销售数量", required = true, example = "100")
    private Integer quantity;

    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.01", message = "单价必须大于0")
    @Schema(description = "单价", required = true, example = "80.00")
    private BigDecimal unitPrice;

    @Schema(description = "税率", example = "0.13")
    private BigDecimal taxRate;

    @Schema(description = "备注")
    private String remark;
}
