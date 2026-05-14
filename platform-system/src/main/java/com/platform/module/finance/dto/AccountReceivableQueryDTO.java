package com.platform.module.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 应收账款查询DTO
 *
 * @author platform
 * @since 2026-03-27
 */
@Data
@Schema(description = "应收账款查询参数")
public class AccountReceivableQueryDTO {

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页条数", example = "20")
    private Integer pageSize = 20;

    @Schema(description = "应收账款单号")
    private String arNo;

    @Schema(description = "客户名称（模糊查询）")
    private String customerName;

    @Schema(description = "来源单据编号")
    private String sourceNo;

    @Schema(description = "状态 UNPAID/PARTIAL/PAID/OVERDUE/WRITTEN_OFF")
    private String status;

    @Schema(description = "账款类型 GOODS/FREIGHT/SERVICE/OTHER")
    private String arType;

    @Schema(description = "是否逾期 0否 1是")
    private Integer isOverdue;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "客户ID")
    private Long customerId;

    @Schema(description = "到期日开始")
    private String dueDateStart;

    @Schema(description = "到期日结束")
    private String dueDateEnd;
}
