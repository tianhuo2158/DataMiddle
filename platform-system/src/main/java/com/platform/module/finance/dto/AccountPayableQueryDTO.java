package com.platform.module.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 应付账款查询DTO
 *
 * @author platform
 * @since 2026-03-23
 */
@Data
@Schema(description = "应付账款查询条件")
public class AccountPayableQueryDTO {

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商名称（模糊）")
    private String supplierName;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "状态 UNPAID/PARTIAL/PAID/OVERDUE/CANCELLED")
    private String status;

    @Schema(description = "账款类型 GOODS/FREIGHT/TAX/OTHER")
    private String apType;

    @Schema(description = "关联单据编号")
    private String sourceNo;

    @Schema(description = "到期日期-开始")
    private LocalDate dueDateStart;

    @Schema(description = "到期日期-结束")
    private LocalDate dueDateEnd;

    @Schema(description = "账款日期-开始")
    private LocalDate apDateStart;

    @Schema(description = "账款日期-结束")
    private LocalDate apDateEnd;

    @Schema(description = "是否逾期 0-否 1-是")
    private Integer isOverdue;

    @Schema(description = "页码", defaultValue = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页条数", defaultValue = "10")
    private Integer pageSize = 10;
}
