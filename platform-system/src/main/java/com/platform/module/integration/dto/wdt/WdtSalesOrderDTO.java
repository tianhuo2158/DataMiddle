package com.platform.module.integration.dto.wdt;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 旺店通销售订单DTO
 */
@Data
@Schema(description = "旺店通销售订单DTO")
public class WdtSalesOrderDTO {

    @Schema(description = "旺店通订单号")
    private String wdtOrderNo;

    @Schema(description = "门店编码")
    private String shopCode;

    @Schema(description = "门店名称")
    private String shopName;

    @Schema(description = "订单日期")
    private LocalDateTime orderDate;

    @Schema(description = "客户名称")
    private String customerName;

    @Schema(description = "客户电话")
    private String customerPhone;

    @Schema(description = "订单金额")
    private BigDecimal totalAmount;

    @Schema(description = "支付方式")
    private String paymentMethod;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "订单明细")
    private List<WdtSalesOrderDetailDTO> details;
}
