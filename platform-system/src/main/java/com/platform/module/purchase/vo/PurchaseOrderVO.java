package com.platform.module.purchase.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购订单VO
 *
 * @author platform
 * @since 2026-01-03
 */
@Data
@Schema(description = "采购订单VO")
public class PurchaseOrderVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "采购单号")
    private String orderNo;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "采购法人主体ID")
    private Long legalEntityId;

    @Schema(description = "订单日期")
    private LocalDate orderDate;

    @Schema(description = "期望交货日期")
    private LocalDate expectedDeliveryDate;

    @Schema(description = "收货仓库ID")
    private Long warehouseId;

    @Schema(description = "订单总金额")
    private BigDecimal totalAmount;

    @Schema(description = "状态: 0-草稿 1-待审核 2-已审核 3-部分入库 4-全部入库 9-已取消")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "审核人")
    private String approveBy;

    @Schema(description = "审核时间")
    private LocalDateTime approveTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "订单明细列表")
    private List<PurchaseOrderItemVO> items;
}
