package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 库存周转分析实体类
 */
@Data
@TableName("inv_stock_turnover_analysis")
public class StockTurnoverAnalysis implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("legal_entity_id")
    private Long legalEntityId;
    
    @TableField("analysis_no")
    private String analysisNo;
    
    @TableField("analysis_date")
    private LocalDate analysisDate;
    
    @TableField("analysis_period_start")
    private LocalDate analysisPeriodStart;
    
    @TableField("analysis_period_end")
    private LocalDate analysisPeriodEnd;
    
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
    
    @TableField("product_category")
    private String productCategory;
    
    @TableField("beginning_stock")
    private BigDecimal beginningStock;
    
    @TableField("ending_stock")
    private BigDecimal endingStock;
    
    @TableField("avg_stock")
    private BigDecimal avgStock;
    
    @TableField("total_sales_quantity")
    private BigDecimal totalSalesQuantity;
    
    @TableField("total_sales_cost")
    private BigDecimal totalSalesCost;
    
    @TableField("avg_stock_cost")
    private BigDecimal avgStockCost;
    
    @TableField("turnover_rate")
    private BigDecimal turnoverRate;
    
    @TableField("turnover_days")
    private BigDecimal turnoverDays;
    
    @TableField("days_since_last_sale")
    private Integer daysSinceLastSale;
    
    @TableField("stagnant_level")
    private String stagnantLevel;
    
    @TableField("stagnant_amount")
    private BigDecimal stagnantAmount;
    
    @TableField("stagnant_reason")
    private String stagnantReason;
    
    @TableField("suggestion")
    private String suggestion;
    
    @TableField("status")
    private String status;
    
    @TableField("processor_id")
    private Long processorId;
    
    @TableField("processor_name")
    private String processorName;
    
    @TableField("process_time")
    private LocalDateTime processTime;
    
    @TableField("process_result")
    private String processResult;
    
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
