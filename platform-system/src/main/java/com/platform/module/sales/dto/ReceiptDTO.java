package com.platform.module.sales.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 签收确认DTO
 *
 * @author Platform
 * @date 2026-01-26
 */
@Data
public class ReceiptDTO {

    /**
     * 发货单ID
     */
    @NotNull(message = "发货单ID不能为空")
    private Long deliveryId;

    /**
     * 签收状态: 1-已签收 2-拒收
     */
    @NotNull(message = "签收状态不能为空")
    private Integer receiptStatus;

    /**
     * 签收人
     */
    private String receiptPerson;

    /**
     * 签收人电话
     */
    private String receiptPhone;

    /**
     * 签收照片URL
     */
    private String receiptPhoto;

    /**
     * 签收备注
     */
    private String receiptRemark;

    /**
     * GPS位置
     */
    private String gpsLocation;

    /**
     * 签收时间（可选，默认当前时间）
     */
    private LocalDateTime receiptTime;
}
