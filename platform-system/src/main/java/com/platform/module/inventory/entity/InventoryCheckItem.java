package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 库存盘点明细实体类
 */
@Data
@TableName("inventory_check_item")
public class InventoryCheckItem implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("check_id")
    private Long checkId;
    
    @TableField("legal_entity_id")
    private Long legalEntityId;
    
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
    
    @TableField("batch_no")
    private String batchNo;
    
    @TableField("production_date")
    private LocalDate productionDate;
    
    @TableField("expire_date")
    private LocalDate expireDate;
    
    @TableField("warehouse_id")
    private Long warehouseId;
    
    @TableField("warehouse_name")
    private String warehouseName;
    
    @TableField("location_code")
    private String locationCode;
    
    @TableField("book_quantity")
    private BigDecimal bookQuantity;
    
    @TableField("book_amount")
    private BigDecimal bookAmount;
    
    @TableField("actual_quantity")
    private BigDecimal actualQuantity;
    
    @TableField("actual_amount")
    private BigDecimal actualAmount;
    
    @TableField("diff_quantity")
    private BigDecimal diffQuantity;
    
    @TableField("diff_amount")
    private BigDecimal diffAmount;
    
    @TableField("diff_type")
    private String diffType;
    
    @TableField("diff_reason")
    private String diffReason;
    
    @TableField("handler")
    private String handler;
    
    @TableField("handle_time")
    private LocalDateTime handleTime;
    
    @TableField("recheck_required")
    private Boolean recheckRequired;
    
    @TableField("recheck_quantity")
    private BigDecimal recheckQuantity;
    
    @TableField("recheck_time")
    private LocalDateTime recheckTime;
    
    @TableField("rechecker")
    private String rechecker;
    
    @TableField("remark")
    private String remark;
    
    @TableField("created_time")
    private LocalDateTime createdTime;
    
    @TableField("updated_time")
    private LocalDateTime updatedTime;
}
