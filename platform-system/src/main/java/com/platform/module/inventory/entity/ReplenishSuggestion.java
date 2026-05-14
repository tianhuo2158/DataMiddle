package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 补货建议实体类
 */
@Data
@TableName("inv_replenish_suggestion")
public class ReplenishSuggestion implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("legal_entity_id")
    private Long legalEntityId;
    
    @TableField("suggestion_no")
    private String suggestionNo;
    
    @TableField("suggestion_date")
    private LocalDate suggestionDate;
    
    @TableField("warehouse_id")
    private Long warehouseId;
    
    @TableField("warehouse_name")
    private String warehouseName;
    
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
    
    @TableField("current_stock")
    private BigDecimal currentStock;
    
    @TableField("safe_stock")
    private BigDecimal safeStock;
    
    @TableField("max_stock")
    private BigDecimal maxStock;
    
    @TableField("daily_avg_sales")
    private BigDecimal dailyAvgSales;
    
    @TableField("lead_time_days")
    private Integer leadTimeDays;
    
    @TableField("suggest_quantity")
    private BigDecimal suggestQuantity;
    
    @TableField("suggest_amount")
    private BigDecimal suggestAmount;
    
    @TableField("unit_cost")
    private BigDecimal unitCost;
    
    @TableField("urgency_level")
    private String urgencyLevel;
    
    @TableField("stock_out_risk")
    private Integer stockOutRisk;
    
    @TableField("status")
    private String status;
    
    @TableField("adopted_by")
    private Long adoptedBy;
    
    @TableField("adopted_name")
    private String adoptedName;
    
    @TableField("adopted_time")
    private LocalDateTime adoptedTime;
    
    @TableField("purchase_order_id")
    private Long purchaseOrderId;
    
    @TableField("purchase_order_no")
    private String purchaseOrderNo;
    
    @TableField("ignored_by")
    private Long ignoredBy;
    
    @TableField("ignored_name")
    private String ignoredName;
    
    @TableField("ignored_time")
    private LocalDateTime ignoredTime;
    
    @TableField("ignored_reason")
    private String ignoredReason;
    
    @TableField("remark")
    private String remark;
    
    @TableField("created_time")
    private LocalDateTime createdTime;
    
    @TableField("updated_time")
    private LocalDateTime updatedTime;
    
    @TableField("created_by")
    private Long createdBy;
    
    @TableField("updated_by")
    private Long updatedBy;
    
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
