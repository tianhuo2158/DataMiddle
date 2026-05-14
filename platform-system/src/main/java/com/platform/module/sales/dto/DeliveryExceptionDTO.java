package com.platform.module.sales.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 发货异常DTO
 *
 * @author Platform
 * @date 2026-01-26
 */
@Data
public class DeliveryExceptionDTO {

    /**
     * 异常ID（处理异常时必传）
     */
    private Long id;

    /**
     * 发货单ID（上报异常时必传）
     */
    private Long deliveryId;

    /**
     * 订单ID（上报异常时必传）
     */
    private Long orderId;

    /**
     * 异常类型：DAMAGED-破损 SHORT-短缺 REJECT-拒收 DELAY-延迟 OTHER-其他
     */
    @NotNull(message = "异常类型不能为空")
    private String exceptionType;

    /**
     * 异常描述
     */
    private String exceptionDesc;

    /**
     * 异常照片URL
     */
    private String exceptionPhoto;

    /**
     * 上报人
     */
    private String reportPerson;

    /**
     * 处理结果（处理异常时必传）
     */
    private String handleResult;

    /**
     * 处理备注
     */
    private String handleRemark;
}
