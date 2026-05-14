package com.platform.module.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 批次查询条件DTO
 *
 * @author platform
 * @since 2026-01-07
 */
@Data
@Schema(description = "批次查询条件")
public class BatchQueryDTO {

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "采购订单号")
    private String purchaseOrderNo;

    @Schema(description = "状态: 1-正常 2-锁定 3-过期")
    private Integer status;

    @Schema(description = "入库日期开始")
    private LocalDate inboundDateStart;

    @Schema(description = "入库日期结束")
    private LocalDate inboundDateEnd;

    @Schema(description = "是否即将过期 (7天内)")
    private Boolean expiringSoon;

    @Schema(description = "是否已过期")
    private Boolean expired;
}
