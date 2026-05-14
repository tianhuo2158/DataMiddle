package com.platform.module.sales.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售出库明细VO
 *
 * @author system
 * @since 2026-01-26
 */
@Data
@Schema(description = "销售出库明细VO")
public class SalesDeliveryItemVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "出库单ID")
    private Long deliveryId;

    @Schema(description = "订单明细ID")
    private Long orderItemId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "规格型号")
    private String specification;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "订单数量")
    private Integer orderQuantity;

    @Schema(description = "出库数量")
    private Integer deliveryQuantity;

    @Schema(description = "单价")
    private BigDecimal price;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "备注")
    private String remark;
}
