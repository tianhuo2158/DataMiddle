package com.platform.module.sales.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售订单VO
 *
 * @author platform
 * @since 2026-01-04
 */
@Data
@Schema(description = "销售订单VO")
public class SalesOrderVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "销售单号")
    private String orderNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "销售法人主体ID")
    private Long legalEntityId;

    @Schema(description = "订单日期")
    private LocalDate orderDate;

    @Schema(description = "预计交货日期")
    private LocalDate expectedDeliveryDate;

    @Schema(description = "发货仓库ID")
    private Long warehouseId;

    @Schema(description = "订单总金额")
    private BigDecimal totalAmount;

    @Schema(description = "状态: 0-草稿 1-待审核 2-已审核 3-部分出库 4-全部出库 9-已取消")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "审核人")
    private String approveBy;

    @Schema(description = "审核时间")
    private LocalDateTime approveTime;

    @Schema(description = "旺店通推送状态: 0-未推送 1-已推送 2-推送失败")
    private Integer wdtPushStatus;

    @Schema(description = "旺店通订单号")
    private String wdtOrderNo;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "订单明细列表")
    private List<SalesOrderItemVO> items;
}
