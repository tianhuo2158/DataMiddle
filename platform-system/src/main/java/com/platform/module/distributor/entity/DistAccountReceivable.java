package com.platform.module.distributor.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("dist_account_receivable")
@Schema(description = "应收账款实体")
public class DistAccountReceivable {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "应收单号")
    private String receivableNo;

    @Schema(description = "分销商ID")
    private Long distributorId;

    @Schema(description = "分销商编码")
    private String distributorCode;

    @Schema(description = "分销商名称")
    private String distributorName;

    @Schema(description = "类型:1-销货应收 2-退货应付")
    private Integer receivableType;

    @Schema(description = "来源订单ID")
    private Long sourceOrderId;

    @Schema(description = "来源订单号")
    private String sourceOrderNo;

    @Schema(description = "应收金额")
    private BigDecimal receivableAmount;

    @Schema(description = "已收金额")
    private BigDecimal receivedAmount;

    @Schema(description = "剩余金额")
    private BigDecimal remainAmount;

    @Schema(description = "应收日期")
    private LocalDate receivableDate;

    @Schema(description = "应收到期日")
    private LocalDate dueDate;

    @Schema(description = "状态:1-未收款 2-部分收款 3-已收款 4-逾期")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private String createBy;
}
