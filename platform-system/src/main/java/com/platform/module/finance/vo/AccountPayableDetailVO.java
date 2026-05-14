package com.platform.module.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 应付账款详情VO
 *
 * @author platform
 * @since 2026-03-23
 */
@Data
@Schema(description = "应付账款详情")
public class AccountPayableDetailVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "应付账款单号")
    private String apNo;

    @Schema(description = "法人主体名称")
    private String legalEntityName;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "关联单据类型")
    private String sourceType;

    @Schema(description = "关联单据编号")
    private String sourceNo;

    @Schema(description = "账款类型")
    private String apType;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "应付总金额")
    private BigDecimal totalAmount;

    @Schema(description = "已付金额")
    private BigDecimal paidAmount;

    @Schema(description = "未付金额")
    private BigDecimal unpaidAmount;

    @Schema(description = "账款日期")
    private LocalDate apDate;

    @Schema(description = "到期日期")
    private LocalDate dueDate;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "是否逾期")
    private Integer isOverdue;

    @Schema(description = "逾期天数")
    private Integer overdueDays;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "付款记录列表")
    private List<PaymentRecordVO> paymentRecords;
}
