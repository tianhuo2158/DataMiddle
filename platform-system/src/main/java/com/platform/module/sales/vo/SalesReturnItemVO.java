package com.platform.module.sales.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 销售退货明细VO
 *
 * @author system
 * @since 2026-01-17
 */
@Data
@Schema(description = "销售退货明细信息")
public class SalesReturnItemVO {

    @Schema(description = "明细ID")
    private Long id;

    @Schema(description = "退货单ID")
    private Long returnId;

    @Schema(description = "原订单明细ID")
    private Long orderItemId;

    @Schema(description = "原出库单明细ID")
    private Long deliveryItemId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品规格")
    private String productSpec;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "退货数量")
    private Integer quantity;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "明细退货原因")
    private String reason;

    @Schema(description = "原因分类")
    private Integer reasonType;

    @Schema(description = "原因分类名称")
    private String reasonTypeName;

    @Schema(description = "质量状态")
    private Integer qualityStatus;

    @Schema(description = "质量状态名称")
    private String qualityStatusName;

    @Schema(description = "质量备注")
    private String qualityRemark;

    @Schema(description = "已入库数量")
    private Integer inboundQuantity;

    @Schema(description = "入库时间")
    private LocalDateTime inboundTime;
}
