package com.platform.module.logistics.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 发货确认DTO
 *
 * @author system
 * @since 2026-01-26
 */
@Data
public class DeliveryConfirmDTO {

    /**
     * 出库单ID
     */
    @NotNull(message = "出库单ID不能为空")
    private Long deliveryId;

    /**
     * 物流公司
     */
    @NotBlank(message = "物流公司不能为空")
    private String logisticsCompany;

    /**
     * 物流单号
     */
    @NotBlank(message = "物流单号不能为空")
    private String trackingNo;

    /**
     * 备注
     */
    private String remark;
}
