package com.platform.module.sales.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售订单明细VO
 *
 * @author platform
 * @since 2026-01-04
 */
@Data
@Schema(description = "销售订单明细VO")
public class SalesOrderItemVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "销售数量")
    private Integer quantity;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "已出库数量")
    private Integer deliveredQuantity;

    @Schema(description = "待出库数量")
    private Integer pendingQuantity;

    @Schema(description = "税率")
    private BigDecimal taxRate;

    @Schema(description = "备注")
    private String remark;
}
