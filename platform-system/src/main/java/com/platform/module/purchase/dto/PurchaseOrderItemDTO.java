package com.platform.module.purchase.dto;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 采购订单明细DTO
 */
@Data
public class PurchaseOrderItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long requisitionItemId;   // 关联申请明细ID
    private Long productId;           // 商品ID
    private String productName;       // 商品名称
    private String productCode;       // 商品编码
    private String specification;     // 规格型号
    private String unit;              // 单位
    private BigDecimal quantity;      // 订购数量
    private BigDecimal unitPrice;     // 单价
    private BigDecimal discountRate;  // 折扣率%
    private BigDecimal taxRate;       // 税率%
    private LocalDate requiredDate;   // 要求交货日期
    private String qualityStandard;   // 质量标准
    private String remark;            // 备注
}
