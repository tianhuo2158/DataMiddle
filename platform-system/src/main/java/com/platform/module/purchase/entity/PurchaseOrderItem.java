package com.platform.module.purchase.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购订单明细表实体类
 */
@Data
@TableName("purchase_order_item")
public class PurchaseOrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long orderId;
    private String orderNo;
    private Integer lineNumber;
    private Long requisitionItemId;
    private Long productId;
    private String productName;
    private String productCode;
    private String specification;
    private String unit;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal discountRate;
    private BigDecimal taxRate;
    private BigDecimal subtotal;
    private BigDecimal receivedQuantity;
    private BigDecimal invoicedQuantity;
    private LocalDate requiredDate;
    private LocalDate promisedDate;
    private String qualityStandard;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
