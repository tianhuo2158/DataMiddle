package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 销售订单实体类
 *
 * @author platform
 * @since 2026-01-04
 */
@Data
@TableName("tb_sales_order")
@Schema(description = "销售订单")
public class SalesOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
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

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "审核状态: 0-待审核 1-已审核 2-审核拒绝")
    private Integer auditStatus;

    @Schema(description = "审核人")
    private String approveBy;

    @Schema(description = "审核时间")
    private LocalDateTime approveTime;

    @Schema(description = "审核备注")
    private String auditRemark;

    @Schema(description = "旺店通推送状态: 0-未推送 1-已推送 2-推送失败")
    private Integer wdtPushStatus;

    @Schema(description = "旺店通订单号")
    private String wdtOrderNo;

    @Schema(description = "物流公司编码")
    private String logisticsCode;

    @Schema(description = "物流公司名称")
    private String logisticsName;

    @Schema(description = "快递单号")
    private String trackingNo;

    @Schema(description = "发货时间")
    private LocalDateTime shippedTime;

    @Schema(description = "签收时间")
    private LocalDateTime deliveredTime;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Schema(description = "创建人")
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @Schema(description = "更新人")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    @Schema(description = "逻辑删除: 0-未删除 1-已删除")
    @TableLogic
    private Integer deleted;
}
