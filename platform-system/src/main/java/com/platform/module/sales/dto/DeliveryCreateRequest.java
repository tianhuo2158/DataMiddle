package com.platform.module.sales.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 创建发货单请求
 */
@Data
public class DeliveryCreateRequest {
    
    /**
     * 出库单ID
     */
    private Long outboundId;
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 收货人
     */
    private String consignee;
    
    /**
     * 收货电话
     */
    private String consigneePhone;
    
    /**
     * 收货地址
     */
    private String consigneeAddress;
    
    /**
     * 物流公司
     */
    private String logisticsCompany;
    
    /**
     * 物流公司编码
     */
    private String logisticsCode;
    
    /**
     * 运费
     */
    private BigDecimal freightAmount;
    
    /**
     * 发货明细
     */
    private List<DeliveryItemRequest> items;
    
    /**
     * 备注
     */
    private String remark;
    
    @Data
    public static class DeliveryItemRequest {
        /**
         * 出库单明细ID
         */
        private Long outboundItemId;
        
        /**
         * 商品ID
         */
        private Long productId;
        
        /**
         * 发货数量
         */
        private BigDecimal quantity;
        
        /**
         * 单价
         */
        private BigDecimal price;
        
        /**
         * 批次号
         */
        private String batchNo;
    }
}
