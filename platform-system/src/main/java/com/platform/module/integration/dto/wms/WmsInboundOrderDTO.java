package com.platform.module.integration.dto.wms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * WMS入库单DTO
 */
@Data
@Schema(description = "WMS入库单DTO")
public class WmsInboundOrderDTO {

    @Schema(description = "中台入库单号")
    private String platformInboundNo;

    @Schema(description = "入库类型(1-采购入库 2-生产入库 3-调拨入库 4-退货入库)")
    private Integer inboundType;

    @Schema(description = "仓库编码")
    private String warehouseCode;

    @Schema(description = "供应商编码")
    private String supplierCode;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "预计到货日期")
    private LocalDateTime expectedArrivalDate;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "入库明细")
    private List<WmsInboundOrderDetailDTO> details;
}
