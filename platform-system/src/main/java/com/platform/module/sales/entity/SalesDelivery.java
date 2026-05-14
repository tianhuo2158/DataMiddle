package com.platform.module.sales.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 销售发货单实体类
 *
 * @author platform
 * @since 2026-02-10
 */
@Data
@TableName("tb_sales_delivery")
@Schema(description = "销售发货单")
public class SalesDelivery implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "发货单ID")
    private Long id;

    @Schema(description = "发货单号")
    private String deliveryNo;

    @Schema(description = "出库单ID")
    private Long outboundId;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "收货人")
    private String consignee;

    @Schema(description = "收货电话")
    private String consigneePhone;

    @Schema(description = "收货地址")
    private String consigneeAddress;

    @Schema(description = "物流公司")
    private String logisticsCompany;

    @Schema(description = "物流单号")
    private String logisticsNo;

    @Schema(description = "物流公司编码")
    private String logisticsCode;

    @Schema(description = "预计送达时间")
    private LocalDateTime estimatedDeliveryTime;

    @Schema(description = "状态：0-待发货，1-已发货，2-运输中，3-已签收，4-异常，5-已取消")
    private Integer status;

    @Schema(description = "发货时间")
    private LocalDateTime shipTime;

    @Schema(description = "发货人")
    private String shipUser;

    @Schema(description = "签收时间")
    private LocalDateTime confirmTime;

    @Schema(description = "签收人")
    private String confirmUser;

    @Schema(description = "发货总金额")
    private BigDecimal totalAmount;

    @Schema(description = "运费")
    private BigDecimal freightAmount;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "创建人")
    private String createUser;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Schema(description = "更新人")
    private String updateUser;

    @Schema(description = "逻辑删除：0-未删除，1-已删除")
    @TableLogic
    private Integer isDeleted;
}
