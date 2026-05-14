package com.platform.module.sales.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售退货明细DTO
 *
 * @author system
 * @since 2026-01-17
 */
@Data
@Schema(description = "销售退货明细")
public class SalesReturnItemDTO {

    @Schema(description = "原订单明细ID（可选）", example = "1")
    private Long orderItemId;

    @Schema(description = "原出库单明细ID（可选）", example = "1")
    private Long deliveryItemId;

    @Schema(description = "商品ID", example = "1")
    private Long productId;

    @Schema(description = "商品编码", example = "P001")
    private String productCode;

    @Schema(description = "批次号（可选）", example = "B20260117001")
    private String batchNo;

    @Schema(description = "退货数量", example = "10")
    private Integer quantity;

    @Schema(description = "单价", example = "100.00")
    private BigDecimal unitPrice;

    @Schema(description = "明细退货原因", example = "颜色不符")
    private String reason;

    @Schema(description = "原因分类: 1-质量问题 2-规格错误 3-数量错误 4-破损 5-其他", example = "1")
    private Integer reasonType;

    @Schema(description = "质量状态: 1-合格可再销售 2-不合格需报废 3-可返工", example = "2")
    private Integer qualityStatus;

    @Schema(description = "质量备注", example = "包装破损")
    private String qualityRemark;
}
