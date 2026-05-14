package com.platform.module.purchase.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 采购申请明细DTO
 *
 * @author Platform
 * @date 2026-02-05
 */
@Data
public class RequisitionItemDTO {

    /**
     * 商品ID
     */
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空")
    private String productName;

    /**
     * 商品编码
     */
    private String productCode;

    /**
     * 规格型号
     */
    private String specification;

    /**
     * 单位
     */
    private String unit;

    /**
     * 申请数量
     */
    @NotNull(message = "申请数量不能为空")
    private Integer quantity;

    /**
     * 预估单价
     */
    private BigDecimal estimatedPrice;

    /**
     * 需求日期
     */
    @NotNull(message = "需求日期不能为空")
    private LocalDate requiredDate;

    /**
     * 用途说明
     */
    private String purpose;

    /**
     * 备注
     */
    private String remark;
}
