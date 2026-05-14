package com.platform.module.logistics.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 物流查询DTO
 *
 * @author system
 * @since 2026-01-26
 */
@Data
public class LogisticsTrackQueryDTO {

    /**
     * 物流单号
     */
    @NotBlank(message = "物流单号不能为空")
    private String trackingNo;

    /**
     * 物流公司编码
     */
    @NotBlank(message = "物流公司编码不能为空")
    private String companyCode;
}
