package com.platform.module.event.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存变动事件
 * 
 * @author platform
 * @since 2026-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryChangeEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 事件ID
     */
    private String eventId;
    
    /**
     * 事件类型：INBOUND-入库, OUTBOUND-出库, TRANSFER-调拨, CHECK-盘点
     */
    private String eventType;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品编码
     */
    private String productCode;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 仓库ID
     */
    private Long warehouseId;
    
    /**
     * 仓库名称
     */
    private String warehouseName;
    
    /**
     * 批次号
     */
    private String batchNo;
    
    /**
     * 变动数量（正数为增加，负数为减少）
     */
    private BigDecimal changeQuantity;
    
    /**
     * 变动前数量
     */
    private BigDecimal beforeQuantity;
    
    /**
     * 变动后数量
     */
    private BigDecimal afterQuantity;
    
    /**
     * 单据号
     */
    private String billNo;
    
    /**
     * 单据类型
     */
    private String billType;
    
    /**
     * 操作人
     */
    private String operator;
    
    /**
     * 事件发生时间
     */
    private LocalDateTime eventTime;
    
    /**
     * 备注
     */
    private String remark;
}
