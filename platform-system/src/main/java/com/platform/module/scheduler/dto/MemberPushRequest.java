package com.platform.module.scheduler.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 会员数据推送请求DTO
 * 
 * @author platform
 * @since 2026-01-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "会员数据推送请求")
public class MemberPushRequest {
    
    @Schema(description = "客户ID", required = true)
    private Long customerId;
    
    @Schema(description = "客户编码")
    private String customerCode;
    
    @Schema(description = "客户名称")
    private String customerName;
    
    @Schema(description = "推送类型: INFO-会员信息, ORDER-订单数据, POINTS-积分变动, " +
            "LEVEL-等级变更, RFM-RFM分析数据", required = true)
    private String pushType;
    
    @Schema(description = "数据内容（JSON格式）")
    private Map<String, Object> data;
    
    @Schema(description = "推送目标系统: CRM-客户关系系统, MA-营销自动化, BI-商业智能")
    private String targetSystem;
    
    @Schema(description = "推送时间")
    private LocalDateTime pushTime;
    
    @Schema(description = "备注")
    private String remark;
}
