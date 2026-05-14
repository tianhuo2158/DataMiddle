package com.platform.module.oms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 订单推送结果DTO
 */
@Data
@Schema(description = "订单推送结果")
public class OrderPushResult {
    
    @Schema(description = "是否推送成功")
    private Boolean success;
    
    @Schema(description = "数据中心订单ID")
    private Long platformOrderId;
    
    @Schema(description = "数据中心订单号")
    private String platformOrderNo;
    
    @Schema(description = "推送消息")
    private String message;
    
    @Schema(description = "错误信息")
    private String errorMessage;
}
