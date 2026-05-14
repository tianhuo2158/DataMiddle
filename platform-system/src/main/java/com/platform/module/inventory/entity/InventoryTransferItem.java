package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 库存调拨明细实体类
 */
@Data
@TableName("inventory_transfer_item")
public class InventoryTransferItem implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("transfer_id")
    private Long transferId;
    
    @TableField("legal_entity_id")
    private Long legalEntityId;
    
    // 商品信息
    @TableField("product_id")
    private Long productId;
    
    @TableField("product_code")
    private String productCode;
    
    @TableField("product_name")
    private String productName;
    
    @TableField("product_spec")
    private String productSpec;
    
    @TableField("product_unit")
    private String productUnit;
    
    // 批次信息
    @TableField("batch_no")
    private String batchNo;
    
    @TableField("production_date")
    private LocalDate productionDate;
    
    @TableField("expire_date")
    private LocalDate expireDate;
    
    // 调拨数量
    @TableField("transfer_quantity")
    private BigDecimal transferQuantity;
    
    @TableField("transfer_amount")
    private BigDecimal transferAmount;
    
    @TableField("unit_cost")
    private BigDecimal unitCost;
    
    // 实收数量
    @TableField("received_quantity")
    private BigDecimal receivedQuantity;
    
    @TableField("diff_quantity")
    private BigDecimal diffQuantity;
    
    @TableField("diff_reason")
    private String diffReason;
    
    @TableField("remark")
    private String remark;
    
    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(value = "updated_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
}
