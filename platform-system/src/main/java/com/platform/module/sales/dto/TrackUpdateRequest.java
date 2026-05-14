package com.platform.module.sales.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 物流跟踪更新请求
 */
@Data
public class TrackUpdateRequest {
    
    /**
     * 物流跟踪ID
     */
    private Long trackId;
    
    /**
     * 当前状态
     */
    private Integer status;
    
    /**
     * 状态描述
     */
    private String statusDesc;
    
    /**
     * 当前位置
     */
    private String currentLocation;
    
    /**
     * 预计送达时间
     */
    private LocalDateTime estimatedDeliveryTime;
    
    /**
     * 是否异常
     */
    private Integer isException;
    
    /**
     * 异常原因
     */
    private String exceptionReason;
    
    /**
     * 备注
     */
    private String remark;
}
