package com.platform.module.sales.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 销售退货创建DTO
 *
 * @author system
 * @since 2026-01-17
 */
@Data
@Schema(description = "销售退货创建请求")
public class SalesReturnDTO {

    @Schema(description = "原销售订单ID", example = "1")
    private Long orderId;

    @Schema(description = "原出库单ID（可选）", example = "1")
    private Long deliveryId;

    @Schema(description = "客户ID", example = "1")
    private Long customerId;

    @Schema(description = "客户编码", example = "C001")
    private String customerCode;

    @Schema(description = "法人主体ID", example = "1")
    private Long legalEntityId;

    @Schema(description = "退货类型: 1-质量问题 2-订单错误 3-客户原因 4-其他", example = "1")
    private Integer returnType;

    @Schema(description = "退货原因详细描述", example = "产品质量不合格")
    private String returnReason;

    @Schema(description = "退货日期", example = "2026-01-17")
    private LocalDate returnDate;

    @Schema(description = "退货入库仓库ID", example = "1")
    private Long warehouseId;

    @Schema(description = "是否需要质检: 0-否 1-是", example = "1")
    private Integer needQualityCheck;

    @Schema(description = "备注", example = "客户投诉")
    private String remark;

    @Schema(description = "附件URL列表")
    private List<String> attachmentUrls;

    @Schema(description = "退货明细列表")
    private List<SalesReturnItemDTO> items;
}
