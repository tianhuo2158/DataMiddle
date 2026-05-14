package com.platform.module.inventory.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 安全库存预警DTO
 */
@Data
public class SafetyStockAlertDTO {
    
    /** 商品ID */
    private Long productId;
    
    /** 商品编码 */
    private String productCode;
    
    /** 商品名称 */
    private String productName;
    
    /** 仓库ID */
    private Long warehouseId;
    
    /** 仓库名称 */
    private String warehouseName;
    
    /** 当前库存 */
    private BigDecimal currentStock;
    
    /** 锁定库存 */
    private BigDecimal lockedStock;
    
    /** 可用库存 */
    private BigDecimal availableStock;
    
    /** 安全库存 */
    private BigDecimal safetyStock;
    
    /** 最大库存 */
    private BigDecimal maxStock;
    
    /** 缺货量 */
    private BigDecimal shortage;
    
    /** 日均销量(最近30天) */
    private BigDecimal avgDailySales;
    
    /** 建议补货量 */
    private BigDecimal suggestQty;
    
    /** 预计可用天数 */
    private Integer estimatedDays;
    
    /** 预警级别: 1-正常 2-低于安全库存 3-严重缺货 4-缺货 */
    private Integer alertLevel;
    
    /** 预警信息 */
    private String alertMessage;
}
