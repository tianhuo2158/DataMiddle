package com.platform.module.finance.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 应付账款台账实体类
 *
 * @author platform
 * @since 2026-03-23
 */
@Data
@TableName("tb_account_payable")
@Schema(description = "应付账款台账")
public class AccountPayable implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "应付账款单号")
    private String apNo;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "法人主体名称")
    private String legalEntityName;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "关联单据类型 PURCHASE_ORDER-采购订单 PURCHASE_INBOUND-采购入库")
    private String sourceType;

    @Schema(description = "关联单据ID")
    private Long sourceId;

    @Schema(description = "关联单据编号")
    private String sourceNo;

    @Schema(description = "账款类型 GOODS-货款 FREIGHT-运费 TAX-税款 OTHER-其他")
    private String apType;

    @Schema(description = "币种 CNY/USD/EUR")
    private String currency;

    @Schema(description = "汇率")
    private BigDecimal exchangeRate;

    @Schema(description = "原币金额")
    private BigDecimal originalAmount;

    @Schema(description = "应付总金额（本位币）")
    private BigDecimal totalAmount;

    @Schema(description = "已付金额")
    private BigDecimal paidAmount;

    @Schema(description = "未付金额")
    private BigDecimal unpaidAmount;

    @Schema(description = "账款日期")
    private LocalDate apDate;

    @Schema(description = "到期日期")
    private LocalDate dueDate;

    @Schema(description = "付款条件（天数）")
    private Integer paymentTerm;

    @Schema(description = "状态 UNPAID-未付款 PARTIAL-部分付款 PAID-已付款 OVERDUE-已逾期 CANCELLED-已取消")
    private String status;

    @Schema(description = "是否逾期 0-否 1-是")
    private Integer isOverdue;

    @Schema(description = "逾期天数")
    private Integer overdueDays;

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
