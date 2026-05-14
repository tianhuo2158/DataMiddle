package com.platform.module.integration.dto.wms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * WMS出库单明细DTO
 */
@Data
@Schema(description = "WMS出库单明细DTO")
public class WmsOutboundOrderDetailDTO {

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "出库数量")
    private BigDecimal quantity;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "备注")
    private String remark;
}
