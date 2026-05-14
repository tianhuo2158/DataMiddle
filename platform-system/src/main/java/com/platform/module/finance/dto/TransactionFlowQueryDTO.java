package com.platform.module.finance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 统一交易流水查询参数
 *
 * @author platform
 * @since 2026-03-27
 */
@Data
@Schema(description = "交易流水查询参数")
public class TransactionFlowQueryDTO {

    @Schema(description = "流水号")
    private String flowNo;

    @Schema(description = "来源类型: MALL/SALES/OMS/PRESALE/POS")
    private String sourceType;

    @Schema(description = "来源订单号")
    private String sourceOrderNo;

    @Schema(description = "渠道")
    private String channel;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "支付方式")
    private String paymentMethod;

    @Schema(description = "客户名称（模糊）")
    private String customerName;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "开始时间 yyyy-MM-dd HH:mm:ss")
    private String startTime;

    @Schema(description = "结束时间 yyyy-MM-dd HH:mm:ss")
    private String endTime;

    @Schema(description = "最小实收金额")
    private BigDecimal minAmount;

    @Schema(description = "最大实收金额")
    private BigDecimal maxAmount;

    @Schema(description = "页码", defaultValue = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页条数", defaultValue = "20")
    private Integer pageSize = 20;
}
