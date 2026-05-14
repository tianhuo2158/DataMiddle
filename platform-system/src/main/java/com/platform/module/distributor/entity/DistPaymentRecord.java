package com.platform.module.distributor.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("dist_payment_record")
@Schema(description = "收款记录实体")
public class DistPaymentRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "收款单号")
    private String paymentNo;

    @Schema(description = "分销商ID")
    private Long distributorId;

    @Schema(description = "分销商编码")
    private String distributorCode;

    @Schema(description = "分销商名称")
    private String distributorName;

    @Schema(description = "收款金额")
    private BigDecimal paymentAmount;

    @Schema(description = "收款日期")
    private LocalDate paymentDate;

    @Schema(description = "付款方式:1-银行转账 2-现金 3-承兑汇票")
    private Integer paymentMethod;

    @Schema(description = "核销的应收账款ID(逗号分隔)")
    private String receivableIds;

    @Schema(description = "收款银行")
    private String bankName;

    @Schema(description = "收款账号")
    private String bankAccount;

    @Schema(description = "交易流水号")
    private String transactionNo;

    @Schema(description = "备注")
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    private String createBy;
}
