package com.platform.module.sales.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 出库单查询请求
 */
@Data
@Schema(description = "出库单查询请求")
public class OutboundQueryRequest {

    @Schema(description = "出库单号")
    private String outboundNo;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "出库状态")
    private Integer outboundStatus;

    @Schema(description = "当前页")
    private Integer current = 1;

    @Schema(description = "每页大小")
    private Integer size = 10;
}
