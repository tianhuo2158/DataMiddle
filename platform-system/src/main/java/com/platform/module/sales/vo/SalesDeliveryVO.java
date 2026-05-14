package com.platform.module.sales.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售出库单VO
 *
 * @author system
 * @since 2026-01-26
 */
@Data
@Schema(description = "销售出库单VO")
public class SalesDeliveryVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "出库单号")
    private String deliveryNo;

    @Schema(description = "销售订单ID")
    private Long orderId;

    @Schema(description = "销售订单号")
    private String orderNo;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "出库仓库ID")
    private Long warehouseId;

    @Schema(description = "出库仓库名称")
    private String warehouseName;

    @Schema(description = "出库日期")
    private LocalDateTime deliveryTime;

    @Schema(description = "出库总金额")
    private BigDecimal totalAmount;

    @Schema(description = "状态: 0-待出库 1-部分出库 2-全部出库 9-已取消")
    private Integer deliveryStatus;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "物流公司")
    private String logisticsCompany;

    @Schema(description = "物流单号")
    private String logisticsNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "同步到WMS标识: 0-未同步 1-已同步")
    private Integer wmsSyncStatus;

    @Schema(description = "同步到TMS标识: 0-未同步 1-已同步")
    private Integer tmsSyncStatus;

    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    @Schema(description = "更新时间")
    private LocalDateTime updatedTime;

    @Schema(description = "创建人")
    private String createdBy;

    @Schema(description = "更新人")
    private String updatedBy;

    @Schema(description = "出库明细列表")
    private List<SalesDeliveryItemVO> items;
}
