package com.platform.module.inventory.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 库存周转率报表VO
 *
 * @author platform
 * @since 2026-01-09
 */
@Data
public class StockTurnoverReportVO {
    
    /** 仓库编码 */
    private String warehouseCode;
    
    /** 仓库名称 */
    private String warehouseName;
    
    /** 商品编码 */
    private String productCode;
    
    /** 商品名称 */
    private String productName;
    
    /** 统计周期 */
    private String period;
    
    /** 平均库存 */
    private BigDecimal avgStock;
    
    /** 出库总量 */
    private BigDecimal totalOut;
    
    /** 周转率 */
    private BigDecimal turnoverRate;
    
    /** 周转天数 */
    private Integer turnoverDays;
    
    /** 周转次数 */
    private Integer turnoverTimes;
    
    /** 评级 */
    private String rating;
}
