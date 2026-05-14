package com.platform.module.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 批次库存查询DTO
 *
 * @author platform
 * @since 2026-01-09
 */
@Data
@Schema(description = "批次库存查询条件")
public class BatchStockQueryDTO {

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品类型")
    private Integer productType;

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

    @Schema(description = "库龄开始(天)")
    private Integer ageStart;

    @Schema(description = "库龄结束(天)")
    private Integer ageEnd;

    @Schema(description = "入库日期开始")
    private LocalDate inboundDateStart;

    @Schema(description = "入库日期结束")
    private LocalDate inboundDateEnd;

    @Schema(description = "是否即将过期(7天内)")
    private Boolean expiringSoon;

    @Schema(description = "是否已过期")
    private Boolean expired;

    @Schema(description = "预警级别: 0-正常 1-注意 2-警告 3-危险")
    private Integer alertLevel;

    @Schema(description = "是否只显示有库存批次")
    private Boolean onlyAvailable;
}
