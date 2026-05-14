package com.platform.module.finance.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 付款记录实体类
 *
 * @author platform
 * @since 2026-03-23
 */
@Data
@TableName("tb_payment_record")
@Schema(description = "付款记录")
public class PaymentRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "付款流水号")
    private String paymentNo;

    @Schema(description = "关联付款申请ID")
    private Long applicationId;

    @Schema(description = "关联付款申请单号")
    private String applicationNo;

    @Schema(description = "关联应付账款ID")
    private Long apId;

    @Schema(description = "关联应付账款单号")
    private String apNo;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "实际付款金额")
    private BigDecimal paymentAmount;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "付款日期")
    private LocalDate paymentDate;

    @Schema(description = "付款方式 BANK_TRANSFER-银行转账 CASH-现金 CHECK-支票 ONLINE-网银")
    private String paymentMethod;

    @Schema(description = "付款账户")
    private String paymentAccount;

    @Schema(description = "收款账户")
    private String receivingAccount;

    @Schema(description = "银行流水号/交易参考号")
    private String transactionRef;

    @Schema(description = "付款状态 SUCCESS-成功 FAILED-失败 PROCESSING-处理中")
    private String paymentStatus;

    @Schema(description = "付款操作人")
    private String operator;

    @Schema(description = "附件URL（付款凭证）")
    private String attachmentUrl;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建人")
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新人")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    @Schema(description = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @Schema(description = "删除标志 0-未删除 1-已删除")
    @TableLogic
    private Integer isDeleted;
}
