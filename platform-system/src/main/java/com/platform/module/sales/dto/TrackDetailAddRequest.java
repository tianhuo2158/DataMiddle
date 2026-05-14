package com.platform.module.sales.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 物流轨迹明细添加请求
 */
@Data
public class TrackDetailAddRequest {
    
    /**
     * 物流跟踪ID
     */
    private Long trackId;
    
    /**
     * 轨迹时间
     */
    private LocalDateTime trackTime;
    
    /**
     * 轨迹位置
     */
    private String location;
    
    /**
     * 轨迹描述
     */
    private String description;
    
    /**
     * 轨迹状态
     */
    private Integer trackStatus;
    
    /**
     * 操作人
     */
    private String operator;
    
    /**
     * 操作人电话
     */
    private String operatorPhone;
    
    /**
     * 备注
     */
    private String remark;
}
