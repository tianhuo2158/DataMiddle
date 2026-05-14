package com.platform.module.scheduler.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单状态回调请求DTO
 * 
 * @author platform
 * @since 2026-01-11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "订单状态回调请求")
public class OrderCallbackRequest {
    
    @Schema(description = "订单号", required = true)
    private String orderNo;
    
    @Schema(description = "外部订单号（电商平台/WMS系统的订单号）")
    private String externalOrderNo;
    
    @Schema(description = "回调类型: WMS-仓库回调, WDT-旺店通回调, OMS-订单系统回调", required = true)
    private String callbackType;
    
    @Schema(description = "订单状态: CONFIRMED-已确认, PICKING-拣货中, PICKED-已拣货, PACKING-打包中, " +
            "PACKED-已打包, SHIPPED-已发货, DELIVERED-已签收, CANCELLED-已取消", required = true)
    private String orderStatus;
    
    @Schema(description = "物流公司编码")
    private String logisticsCode;
    
    @Schema(description = "物流公司名称")
    private String logisticsName;
    
    @Schema(description = "物流单号")
    private String trackingNo;
    
    @Schema(description = "发货时间")
    private LocalDateTime shippedTime;
    
    @Schema(description = "签收时间")
    private LocalDateTime deliveredTime;
    
    @Schema(description = "取消原因")
    private String cancelReason;
    
    @Schema(description = "备注")
    private String remark;
    
    @Schema(description = "回调时间")
    private LocalDateTime callbackTime;
    
    @Schema(description = "订单明细回调（仅WMS拣货完成时需要）")
    private List<OrderDetailCallback> details;
    
    /**
     * 订单明细回调
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "订单明细回调")
    public static class OrderDetailCallback {
        
        @Schema(description = "商品编码")
        private String productCode;
        
        @Schema(description = "实际拣货数量")
        private BigDecimal actualQuantity;
        
        @Schema(description = "批次号")
        private String batchNo;
        
        @Schema(description = "备注")
        private String remark;
    }
}
