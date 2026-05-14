package com.platform.module.finance.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 应收账款台账实体类
 *
 * @author platform
 * @since 2026-03-27
 */
@Data
@TableName("tb_account_receivable")
@Schema(description = "应收账款台账")
public class AccountReceivable implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "应收账款单号")
    private String arNo;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "法人主体名称")
    private String legalEntityName;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "来源类型 SALES_ORDER/PRESALE/OMS_ORDER")
    private String sourceType;

    @Schema(description = "来源单据ID")
    private Long sourceId;

    @Schema(description = "来源单据编号")
    private String sourceNo;

    @Schema(description = "账款类型 GOODS货款/FREIGHT运费/SERVICE服务费/OTHER其他")
    private String arType;

    @Schema(description = "币种 CNY/USD/EUR")
    private String currency;

    @Schema(description = "汇率")
    private BigDecimal exchangeRate;

    @Schema(description = "开票金额（本位币）")
    private BigDecimal invoiceAmount;

    @Schema(description = "已收金额")
    private BigDecimal receivedAmount;

    @Schema(description = "待收余额")
    private BigDecimal outstanding;

    @Schema(description = "开票日期")
    private LocalDate invoiceDate;

    @Schema(description = "到期日")
    private LocalDate dueDate;

    @Schema(description = "账期（天数）")
    private Integer paymentTerm;

    @Schema(description = "状态 UNPAID未收/PARTIAL部分收款/PAID已全收/OVERDUE逾期/WRITTEN_OFF已核销")
    private String status;

    @Schema(description = "是否逾期 0否 1是")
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

    @Schema(description = "删除标志 0未删除 1已删除")
    @TableLogic
    private Integer isDeleted;
}
