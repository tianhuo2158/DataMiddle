package com.platform.module.purchase.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购收货明细表实体类
 */
@Data
@TableName("purchase_receipt_item")
public class PurchaseReceiptItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long receiptId;
    private String receiptNo;
    private Integer lineNumber;
    private Long orderItemId;
    private Long productId;
    private String productName;
    private String productCode;
    private String specification;
    private String unit;
    private BigDecimal orderQuantity;
    private BigDecimal receivedQuantity;
    private BigDecimal currentQuantity;
    private BigDecimal qualifiedQuantity;
    private BigDecimal unqualifiedQuantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
    private String batchNo;
    private LocalDate productionDate;
    private LocalDate expiryDate;
    private String qualityStatus;
    private String unqualifiedReason;
    private String handlingMethod;
    private String locationCode;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
}
