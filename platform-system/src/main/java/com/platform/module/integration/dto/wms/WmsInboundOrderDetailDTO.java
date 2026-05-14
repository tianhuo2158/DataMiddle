package com.platform.module.integration.dto.wms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * WMS入库单明细DTO
 */
@Data
@Schema(description = "WMS入库单明细DTO")
public class WmsInboundOrderDetailDTO {

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "入库数量")
    private BigDecimal quantity;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "生产日期")
    private LocalDate productionDate;

    @Schema(description = "过期日期")
    private LocalDate expireDate;

    @Schema(description = "备注")
    private String remark;
}
