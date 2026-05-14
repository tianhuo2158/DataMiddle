package com.platform.module.purchase.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购订单主表实体类
 */
@Data
@TableName("purchase_order")
public class PurchaseOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long legalEntityId;
    private String orderNo;
    private LocalDate orderDate;
    private Long requisitionId;
    private String requisitionNo;
    private Long supplierId;
    private String supplierName;
    private String supplierContact;
    private String supplierPhone;
    private String orderType;
    private String paymentMethod;
    private Integer paymentTerm;
    private String currency;
    private BigDecimal exchangeRate;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal freightAmount;
    private BigDecimal taxAmount;
    private BigDecimal finalAmount;
    private LocalDate requiredDate;
    private LocalDate promisedDate;
    private Integer status;
    private String approvalStatus;
    private Integer currentApprovalLevel;
    private Integer requiredApprovalLevel;
    private Boolean sentToSupplier;
    private LocalDateTime sentTime;
    private Boolean confirmedBySupplier;
    private LocalDateTime confirmTime;
    private String buyer;
    private String buyerPhone;
    private String department;
    private String deliveryAddress;
    private Long warehouseId;
    private String warehouseName;
    private String remark;
    private String attachmentUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;
}
