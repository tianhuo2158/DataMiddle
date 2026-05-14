package com.platform.module.sales.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 物流跟踪查询请求
 */
@Data
public class TrackQueryRequest {
    
    /**
     * 发货单ID
     */
    private Long deliveryId;
    
    /**
     * 发货单号
     */
    private String deliveryNo;
    
    /**
     * 物流单号
     */
    private String trackingNo;
    
    /**
     * 物流公司代码
     */
    private String logisticsCode;
    
    /**
     * 状态
     */
    private Integer status;
    
    /**
     * 是否异常：0-正常，1-异常
     */
    private Integer isException;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 页码
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    private Integer pageSize = 10;
}
