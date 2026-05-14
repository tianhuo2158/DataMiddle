package com.platform.module.sales.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/**
 * 销售出库单DTO
 *
 * @author system
 * @since 2026-01-26
 */
@Data
@Schema(description = "销售出库单DTO")
public class SalesDeliveryDTO {

    @Schema(description = "主键ID(更新时需要)")
    private Long id;

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "销售订单ID", required = true)
    private Long orderId;

    @NotNull(message = "仓库ID不能为空")
    @Schema(description = "出库仓库ID", required = true)
    private Long warehouseId;

    @NotNull(message = "出库日期不能为空")
    @Schema(description = "出库日期", required = true, example = "2026-01-26")
    private LocalDate deliveryTime;

    @Schema(description = "物流公司")
    private String logisticsCompany;

    @Schema(description = "物流单号")
    private String logisticsNo;

    @Schema(description = "备注")
    private String remark;

    @NotEmpty(message = "出库明细不能为空")
    @Valid
    @Schema(description = "出库明细列表", required = true)
    private List<SalesDeliveryItemDTO> items;
}
