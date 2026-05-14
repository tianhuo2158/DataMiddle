package com.platform.module.purchase.dto;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 创建采购订单DTO
 */
@Data
public class PurchaseOrderCreateDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long requisitionId;          // 关联申请单ID
    private String requisitionNo;         // 关联申请单号
    private Long supplierId;              // 供应商ID
    private String supplierName;          // 供应商名称
    private String supplierContact;       // 供应商联系人
    private String supplierPhone;         // 供应商电话
    private String orderType;             // 订单类型：NORMAL/URGENT/SAMPLE
    private String paymentMethod;         // 付款方式：PREPAID/COD/MONTHLY
    private Integer paymentTerm;          // 付款账期（天）
    private String currency;              // 币种
    private BigDecimal exchangeRate;      // 汇率
    private BigDecimal discountAmount;    // 折扣金额
    private BigDecimal freightAmount;     // 运费
    private BigDecimal taxAmount;         // 税额
    private LocalDate requiredDate;       // 要求交货日期
    private String buyer;                 // 采购员
    private String buyerPhone;            // 采购员电话
    private String department;            // 采购部门
    private String deliveryAddress;       // 收货地址
    private String remark;                // 备注
    
    private List<PurchaseOrderItemDTO> items;  // 订单明细列表
}
