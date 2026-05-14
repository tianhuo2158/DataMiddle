package com.platform.module.purchase.dto;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购收货单DTO
 * 
 * @author Platform
 * @date 2026-02-05
 */
@Data
public class PurchaseReceiptDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 收货单ID
     */
    private Long id;
    
    /**
     * 采购订单ID
     */
    private Long orderId;
    
    /**
     * 收货日期
     */
    private LocalDateTime receiptDate;
    
    /**
     * 收货人
     */
    private String receiver;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 收货明细列表
     */
    private List<PurchaseReceiptItemDTO> items;
    
    /**
     * 收货明细DTO
     */
    @Data
    public static class PurchaseReceiptItemDTO implements Serializable {
        
        /**
         * 明细ID
         */
        private Long id;
        
        /**
         * 商品ID
         */
        private Long productId;
        
        /**
         * 实收数量
         */
        private BigDecimal receivedQuantity;
        
        /**
         * 备注
         */
        private String remark;
    }
}
