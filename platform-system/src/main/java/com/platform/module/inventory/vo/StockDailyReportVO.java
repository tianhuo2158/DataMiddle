package com.platform.module.inventory.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 库存日报VO
 *
 * @author platform
 * @since 2026-01-09
 */
@Data
public class StockDailyReportVO {
    
    /** 统计日期 */
    private LocalDate reportDate;
    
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
    
    /** 入库数量 */
    private BigDecimal inQuantity;
    
    /** 出库数量 */
    private BigDecimal outQuantity;
    
    /** 期末库存 */
    private BigDecimal endQuantity;
    
    /** 库存金额 */
    private BigDecimal stockAmount;
    
    /** 周转率 */
    private BigDecimal turnoverRate;
}
