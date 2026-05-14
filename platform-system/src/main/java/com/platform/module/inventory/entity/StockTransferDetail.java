package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存调拨单明细实体
 */
@Data
@TableName("inv_stock_transfer_detail")
public class StockTransferDetail {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 调拨单ID */
    private Long transferId;
    
    /** 调拨单号 */
    private String transferNo;
    
    /** 商品ID */
    private Long productId;
    
    /** 商品编码 */
    private String productCode;
    
    /** 商品名称 */
    private String productName;
    
    /** 批次号 */
    private String batchNo;
    
    /** 调拨数量 */
    private BigDecimal transferQty;
    
    /** 单位成本 */
    private BigDecimal unitCost;
    
    /** 金额 */
    private BigDecimal amount;
    
    /** 已调出数量 */
    private BigDecimal outQty;
    
    /** 已调入数量 */
    private BigDecimal inQty;
    
    /** 备注 */
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
