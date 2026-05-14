package com.platform.module.scheduler.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 事件日志实体
 * 
 * @author platform
 * @since 2026-01-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("event_log")
@Schema(description = "事件日志")
public class EventLog {
    
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;
    
    @Schema(description = "事件ID(UUID)")
    private String eventId;
    
    @Schema(description = "事件类型:INVENTORY-库存,ORDER-订单,MEMBER-会员")
    private String eventType;
    
    @Schema(description = "事件子类型:CHANGE-变动,SYNC-同步,STATUS-状态,CALLBACK-回调,PUSH-推送")
    private String eventSubtype;
    
    @Schema(description = "业务类型")
    private String businessType;
    
    @Schema(description = "业务单号")
    private String businessNo;
    
    @Schema(description = "事件来源:SYSTEM-系统,WMS-仓库,WDT-旺店通,OMS-订单系统")
    private String eventSource;
    
    @Schema(description = "事件数据(JSON格式)")
    private String eventData;
    
    @Schema(description = "事件时间")
    private LocalDateTime eventTime;
    
    @Schema(description = "处理状态:SUCCESS-成功,FAILED-失败,RETRYING-重试中")
    private String processStatus;
    
    @Schema(description = "重试次数")
    private Integer retryCount;
    
    @Schema(description = "错误信息")
    private String errorMessage;
    
    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
