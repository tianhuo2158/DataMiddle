package com.platform.module.finance.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 收款记录实体类
 *
 * @author platform
 * @since 2026-03-27
 */
@Data
@TableName("tb_collection_record")
@Schema(description = "收款记录")
public class CollectionRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "收款流水号")
    private String collectionNo;

    @Schema(description = "应收账款ID")
    private Long arId;

    @Schema(description = "应收账款单号（冗余）")
    private String arNo;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户名称（冗余）")
    private String customerName;

    @Schema(description = "本次收款金额")
    private BigDecimal collectionAmount;

    @Schema(description = "收款日期")
    private LocalDate collectionDate;

    @Schema(description = "收款方式 BANK_TRANSFER/ALIPAY/WECHAT/CASH/OTHER")
    private String paymentMethod;

    @Schema(description = "开户银行")
    private String bankName;

    @Schema(description = "银行账号")
    private String bankAccount;

    @Schema(description = "银行/支付流水号")
    private String transactionNo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "操作人")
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

    @Schema(description = "删除标志 0未删除 1已删除")
    @TableLogic
    private Integer isDeleted;
}
