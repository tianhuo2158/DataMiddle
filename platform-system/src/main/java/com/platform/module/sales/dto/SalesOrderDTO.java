package com.platform.module.sales.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 销售订单DTO
 *
 * @author platform
 * @since 2026-01-04
 */
@Data
@Schema(description = "销售订单DTO")
public class SalesOrderDTO {

    @Schema(description = "主键ID(更新时需要)")
    private Long id;

    @NotNull(message = "客户ID不能为空")
    @Schema(description = "客户ID", required = true)
    private Long customerId;

    @NotNull(message = "法人主体ID不能为空")
    @Schema(description = "销售法人主体ID", required = true)
    private Long legalEntityId;

    @NotNull(message = "订单日期不能为空")
    @Schema(description = "订单日期", required = true, example = "2026-01-04")
    private LocalDate orderDate;

    @Schema(description = "预计交货日期", example = "2026-01-10")
    private LocalDate expectedDeliveryDate;

    @NotNull(message = "发货仓库ID不能为空")
    @Schema(description = "发货仓库ID", required = true)
    private Long warehouseId;

    @Schema(description = "备注")
    private String remark;

    @NotEmpty(message = "销售明细不能为空")
    @Valid
    @Schema(description = "销售明细列表", required = true)
    private List<SalesOrderItemDTO> items;
}
