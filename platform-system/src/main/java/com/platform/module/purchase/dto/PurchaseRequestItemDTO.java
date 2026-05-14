package com.platform.module.purchase.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购申请单明细DTO
 */
@Data
public class PurchaseRequestItemDTO {
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 申请单ID
     */
    private Long requestId;
    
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
     * 规格型号
     */
    private String spec;
    
    /**
     * 单位
     */
    private String unit;
    
    /**
     * 申请数量
     */
    private BigDecimal requestQuantity;
    
    /**
     * 预估单价
     */
    private BigDecimal estimatedPrice;
    
    /**
     * 预估金额
     */
    private BigDecimal estimatedAmount;
    
    /**
     * 需求日期
     */
    private LocalDateTime needDate;
    
    /**
     * 用途说明
     */
    private String usagePurpose;
    
    /**
     * 备注
     */
    private String remark;
}
