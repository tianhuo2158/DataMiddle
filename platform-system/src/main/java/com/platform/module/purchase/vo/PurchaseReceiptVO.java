package com.platform.module.purchase.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购收货单VO
 * 
 * @author Platform
 * @date 2026-02-05
 */
@Data
public class PurchaseReceiptVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 收货单ID
     */
    private Long id;
    
    /**
     * 收货单号
     */
    private String receiptNo;
    
    /**
     * 采购订单ID
     */
    private Long orderId;
    
    /**
     * 采购订单号
     */
    private String orderNo;
    
    /**
     * 供应商ID
     */
    private Long supplierId;
    
    /**
     * 供应商名称
     */
    private String supplierName;
    
    /**
     * 收货日期
     */
    private LocalDateTime receiptDate;
    
    /**
     * 收货人
     */
    private String receiver;
    
    /**
     * 仓库ID
     */
    private Long warehouseId;
    
    /**
     * 仓库名称
     */
    private String warehouseName;
    
    /**
     * 收货总数量
     */
    private BigDecimal totalQuantity;
    
    /**
     * 状态：0-待质检 1-质检中 2-已质检 3-已入库
     */
    private Integer status;
    
    /**
     * 状态名称
     */
    private String statusName;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建人
     */
    private String createdBy;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdTime;
    
    /**
     * 收货明细列表
     */
    private List<PurchaseReceiptItemVO> items;
    
    /**
     * 收货明细VO
     */
    @Data
    public static class PurchaseReceiptItemVO implements Serializable {
        
        /**
         * 明细ID
         */
        private Long id;
        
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
         * 订购数量
         */
        private BigDecimal orderedQuantity;
        
        /**
         * 实收数量
         */
        private BigDecimal receivedQuantity;
        
        /**
         * 差异数量
         */
        private BigDecimal differenceQuantity;
        
        /**
         * 单价
         */
        private BigDecimal unitPrice;
        
        /**
         * 金额
         */
        private BigDecimal amount;
        
        /**
         * 备注
         */
        private String remark;
    }
}
