package com.platform.module.integration.dto.wms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * WMS出库单DTO
 */
@Data
@Schema(description = "WMS出库单DTO")
public class WmsOutboundOrderDTO {

    @Schema(description = "中台出库单号")
    private String platformOutboundNo;

    @Schema(description = "出库类型(1-销售出库 2-生产领料 3-调拨出库 4-报废出库)")
    private Integer outboundType;

    @Schema(description = "仓库编码")
    private String warehouseCode;

    @Schema(description = "客户编码")
    private String customerCode;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "收货地址")
    private String deliveryAddress;

    @Schema(description = "收货人")
    private String receiverName;

    @Schema(description = "收货电话")
    private String receiverPhone;

    @Schema(description = "要求出库时间")
    private LocalDateTime requiredOutboundTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "出库明细")
    private List<WmsOutboundOrderDetailDTO> details;
}
