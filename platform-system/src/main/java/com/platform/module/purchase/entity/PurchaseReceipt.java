package com.platform.module.purchase.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购收货单主表实体类
 */
@Data
@TableName("purchase_receipt")
public class PurchaseReceipt implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long legalEntityId;
    private String receiptNo;
    private LocalDate receiptDate;
    private Long orderId;
    private String orderNo;
    private Long supplierId;
    private String supplierName;
    private Long warehouseId;
    private String warehouseName;
    private String receiptType;
    private BigDecimal totalQuantity;
    private BigDecimal totalAmount;
    private BigDecimal receivedQuantity;
    private BigDecimal qualifiedQuantity;
    private BigDecimal unqualifiedQuantity;
    private Integer status;
    private String receiver;
    private String receiverPhone;
    private String logisticsCompany;
    private String logisticsNo;
    private LocalDateTime arrivalTime;
    private LocalDateTime receiptTime;
    private Boolean qualityCheckRequired;
    private String qualityCheckStatus;
    private String qualityChecker;
    private LocalDateTime qualityCheckTime;
    private String inboundStatus;
    private LocalDateTime inboundTime;
    private String remark;
    private String attachmentUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableField(fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;
}
