package com.platform.module.sales.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 创建出库单请求
 */
@Data
@Schema(description = "创建出库单请求")
public class OutboundCreateRequest {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "出库类型：1-销售出库 2-调拨出库 3-其他出库")
    private Integer outboundType;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "出库明细")
    private List<OutboundItemDTO> items;

    @Data
    @Schema(description = "出库明细")
    public static class OutboundItemDTO {
        @Schema(description = "商品ID")
        private Long productId;

        @Schema(description = "商品编码")
        private String productCode;

        @Schema(description = "商品名称")
        private String productName;

        @Schema(description = "SKU ID")
        private Long skuId;

        @Schema(description = "规格")
        private String specification;

        @Schema(description = "单位")
        private String unit;

        @Schema(description = "出库数量")
        private Integer quantity;

        @Schema(description = "批次号")
        private String batchNo;

        @Schema(description = "库位")
        private String location;
    }
}
