package com.platform.module.inventory.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 补货建议DTO
 */
@Data
public class ReplenishSuggestionDTO {
    
    /** 商品ID */
    private Long productId;
    
    /** 商品编码 */
    private String productCode;
    
    /** 商品名称 */
    private String productName;
    
    /** 仓库ID */
    private Long warehouseId;
    
    /** 当前可用库存 */
    private BigDecimal availableStock;
    
    /** 日均销量 */
    private BigDecimal avgDailySales;
    
    /** 安全库存 */
    private BigDecimal safetyStock;
    
    /** 建议补货量 */
    private BigDecimal suggestQty;
    
    /** 补货优先级: 1-紧急 2-高 3-中 4-低 */
    private Integer priority;
    
    /** 预计可用天数 */
    private Integer estimatedDays;
    
    /** 最近30天销量 */
    private BigDecimal sales30Days;
    
    /** 最近7天销量 */
    private BigDecimal sales7Days;
    
    /** 建议理由 */
    private String reason;
}
