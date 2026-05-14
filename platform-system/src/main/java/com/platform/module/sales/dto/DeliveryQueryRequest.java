package com.platform.module.sales.dto;

import lombok.Data;

/**
 * 发货单查询请求
 */
@Data
public class DeliveryQueryRequest {
    
    /**
     * 发货单号
     */
    private String deliveryNo;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 物流单号
     */
    private String logisticsNo;
    
    /**
     * 状态
     */
    private Integer status;
    
    /**
     * 仓库ID
     */
    private Long warehouseId;
    
    /**
     * 当前页
     */
    private Integer current = 1;
    
    /**
     * 每页大小
     */
    private Integer size = 10;
}
