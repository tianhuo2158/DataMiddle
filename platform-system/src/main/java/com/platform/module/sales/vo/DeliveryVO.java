package com.platform.module.sales.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 发货单VO
 */
@Data
public class DeliveryVO {
    
    private Long id;
    private String deliveryNo;
    private Long outboundId;
    private Long orderId;
    private String orderNo;
    private Long warehouseId;
    private String warehouseName;
    
    private String consignee;
    private String consigneePhone;
    private String consigneeAddress;
    
    private String logisticsCompany;
    private String logisticsNo;
    private String logisticsCode;
    private LocalDateTime estimatedDeliveryTime;
    
    private Integer status;
    private String statusName;
    
    private LocalDateTime shipTime;
    private String shipUser;
    
    private LocalDateTime confirmTime;
    private String confirmUser;
    
    private BigDecimal totalAmount;
    private BigDecimal freightAmount;
    
    private String remark;
    
    private LocalDateTime createTime;
    private String createUser;
    
    /**
     * 发货明细
     */
    private List<DeliveryItemVO> items;
    
    /**
     * 获取状态名称
     */
    public String getStatusName() {
        if (status == null) {
            return "Unknown";
        }
        switch (status) {
            case 0: return "Pending";
            case 1: return "Shipped";
            case 2: return "In Transit";
            case 3: return "Delivered";
            case 4: return "Exception";
            case 5: return "Cancelled";
            default: return "Unknown";
        }
    }
    
    @Data
    public static class DeliveryItemVO {
        private Long id;
        private Long deliveryId;
        private Long productId;
        private String productName;
        private String productCode;
        private Long skuId;
        private String skuName;
        private String specification;
        private String unit;
        private BigDecimal quantity;
        private BigDecimal price;
        private BigDecimal amount;
        private String batchNo;
    }
}
