package com.platform.module.inventory.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 库存月报VO
 *
 * @author platform
 * @since 2026-01-09
 */
@Data
public class StockMonthlyReportVO {
    
    /** 统计月份 */
    private String reportMonth;
    
    /** 仓库编码 */
    private String warehouseCode;
    
    /** 仓库名称 */
    private String warehouseName;
    
    /** 商品编码 */
    private String productCode;
    
    /** 商品名称 */
    private String productName;
    
    /** 期初库存 */
    private BigDecimal beginQuantity;
    
    /** 本月入库 */
    private BigDecimal inQuantity;
    
    /** 本月出库 */
    private BigDecimal outQuantity;
    
    /** 期末库存 */
    private BigDecimal endQuantity;
    
    /** 平均库存 */
    private BigDecimal avgQuantity;
    
    /** 最高库存 */
    private BigDecimal maxQuantity;
    
    /** 最低库存 */
    private BigDecimal minQuantity;
    
    /** 库存金额 */
    private BigDecimal stockAmount;
    
    /** 月周转率 */
    private BigDecimal monthlyTurnoverRate;
    
    /** 月周转次数 */
    private Integer turnoverTimes;
}
