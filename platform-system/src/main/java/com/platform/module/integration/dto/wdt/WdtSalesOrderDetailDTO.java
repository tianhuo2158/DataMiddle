package com.platform.module.integration.dto.wdt;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 旺店通销售订单明细DTO
 */
@Data
@Schema(description = "旺店通销售订单明细DTO")
public class WdtSalesOrderDetailDTO {

    @Schema(description = "旺店通商品编码")
    private String wdtProductCode;

    @Schema(description = "中台商品编码")
    private String platformProductCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "数量")
    private BigDecimal quantity;

    @Schema(description = "单价")
    private BigDecimal unitPrice;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "备注")
    private String remark;
}
