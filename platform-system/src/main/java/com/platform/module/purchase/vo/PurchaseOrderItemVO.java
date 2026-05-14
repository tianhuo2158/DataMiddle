package com.platform.module.purchase.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 采购订单明细VO
 *
 * @author platform
 * @since 2026-01-03
 */
@Data
@Schema(description = "采购订单明细VO")
public class PurchaseOrderItemVO {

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

    @Schema(description = "采购数量")
    private Integer quantity;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "已入库数量")
    private Integer receivedQuantity;

    @Schema(description = "待入库数量")
    private Integer pendingQuantity;

    @Schema(description = "备注")
    private String remark;
}
