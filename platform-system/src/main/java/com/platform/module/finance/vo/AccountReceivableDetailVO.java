package com.platform.module.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 应收账款详情VO
 *
 * @author platform
 * @since 2026-03-27
 */
@Data
@Schema(description = "应收账款详情")
public class AccountReceivableDetailVO {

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

    @Schema(description = "来源类型")
    private String sourceType;

    @Schema(description = "来源单据编号")
    private String sourceNo;

    @Schema(description = "账款类型")
    private String arType;

    @Schema(description = "币种")
    private String currency;

    @Schema(description = "开票金额")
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

    @Schema(description = "收款记录列表")
    private List<CollectionRecordVO> collectionRecords;
}
