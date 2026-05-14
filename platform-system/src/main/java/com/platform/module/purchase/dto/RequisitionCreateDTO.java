package com.platform.module.purchase.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 创建采购申请DTO
 *
 * @author Platform
 * @date 2026-02-05
 */
@Data
public class RequisitionCreateDTO {

    /**
     * 申请类型: NORMAL-正常采购 URGENT-紧急采购 PLAN-计划采购
     */
    @NotBlank(message = "申请类型不能为空")
    private String requisitionType;

    /**
     * 优先级: 1-最高 2-高 3-中 4-低 5-最低
     */
    private Integer priority = 3;

    /**
     * 需求日期
     */
    @NotNull(message = "需求日期不能为空")
    private LocalDate requiredDate;

    /**
     * 申请人
     */
    private String applicant;

    /**
     * 申请部门
     */
    private String department;

    /**
     * 申请原因
     */
    private String reason;

    /**
     * 备注
     */
    private String remark;

    /**
     * 法人主体ID
     */
    private Long legalEntityId;

    /**
     * 申请明细列表
     */
    @NotEmpty(message = "申请明细不能为空")
    private List<RequisitionItemDTO> items;
}
