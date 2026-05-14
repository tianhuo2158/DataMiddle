package com.platform.module.distributor.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("dist_order")
@Schema(description = "分销订单实体")
public class DistOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "分销订单号")
    private String orderNo;

    @Schema(description = "分销商ID")
    private Long distributorId;

    @Schema(description = "分销商编码")
    private String distributorCode;

    @Schema(description = "分销商名称")
    private String distributorName;

    @Schema(description = "订单日期")
    private LocalDate orderDate;

    @Schema(description = "期望送货日期")
    private LocalDate expectedDeliveryDate;

    @Schema(description = "订单总数量")
    private Integer totalQty;

    @Schema(description = "订单总金额")
    private BigDecimal totalAmount;

    @Schema(description = "运费")
    private BigDecimal freight;

    @Schema(description = "优惠金额")
    private BigDecimal discountAmount;

    @Schema(description = "应付金额")
    private BigDecimal payAmount;

    @Schema(description = "收货人")
    private String receiverName;

    @Schema(description = "联系电话")
    private String receiverPhone;

    @Schema(description = "收货地址")
    private String receiverAddress;

    @Schema(description = "订单状态:1-待审核 2-已审核 3-已发货 4-已完成 5-已取消")
    private Integer orderStatus;

    @Schema(description = "审核状态:1-待审核 2-已通过 3-已拒绝")
    private Integer auditStatus;

    @Schema(description = "审核说明")
    private String auditReason;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "审核人")
    private String auditBy;

    @Schema(description = "账期:1-15天 2-30天 3-60天")
    private Integer paymentTerm;

    @Schema(description = "账期天数")
    private Integer paymentTermDays;

    @Schema(description = "应付款日期")
    private LocalDate paymentDueDate;

    @Schema(description = "付款状态:1-未付款 2-部分付款 3-已付款")
    private Integer paymentStatus;

    @Schema(description = "已付金额")
    private BigDecimal paidAmount;

    @Schema(description = "数据中心订单ID")
    private Long platformOrderId;

    @Schema(description = "数据中心订单号")
    private String platformOrderNo;

    @Schema(description = "买家留言")
    private String buyerMessage;

    @Schema(description = "备注")
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private String createBy;
    private String updateBy;

    @TableLogic
    private Integer isDeleted;
}
