package com.platform.module.sales.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 出库单详情VO
 */
@Data
@Schema(description = "出库单详情")
public class OutboundOrderVO {

    @Schema(description = "出库单ID")
    private Long outboundId;

    @Schema(description = "出库单号")
    private String outboundNo;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "出库类型")
    private Integer outboundType;

    @Schema(description = "出库类型名称")
    private String outboundTypeName;

    @Schema(description = "出库状态")
    private Integer outboundStatus;

    @Schema(description = "出库状态名称")
    private String outboundStatusName;

    @Schema(description = "总数量")
    private Integer totalQuantity;

    @Schema(description = "审核人")
    private String auditUser;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "出库人")
    private String outboundUser;

    @Schema(description = "出库时间")
    private LocalDateTime outboundTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "出库明细")
    private List<OutboundItemVO> items;

    @Data
    @Schema(description = "出库明细")
    public static class OutboundItemVO {
        @Schema(description = "明细ID")
        private Long itemId;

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
