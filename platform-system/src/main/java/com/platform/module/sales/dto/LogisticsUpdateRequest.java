package com.platform.module.sales.dto;

import lombok.Data;

/**
 * 更新物流信息请求
 */
@Data
public class LogisticsUpdateRequest {
    
    /**
     * 发货单ID
     */
    private Long deliveryId;
    
    /**
     * 物流公司
     */
    private String logisticsCompany;
    
    /**
     * 物流单号
     */
    private String logisticsNo;
    
    /**
     * 物流公司编码
     */
    private String logisticsCode;
}
