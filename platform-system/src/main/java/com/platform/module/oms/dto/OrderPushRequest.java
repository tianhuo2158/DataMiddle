package com.platform.module.oms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单推送到数据中心请求DTO
 */
@Data
@Schema(description = "订单推送请求")
public class OrderPushRequest {
    
    @Schema(description = "OMS订单ID")
    private Long omsOrderId;
    
    @Schema(description = "订单号")
    private String orderNo;
    
    @Schema(description = "客户ID")
    private Long customerId;
    
    @Schema(description = "仓库ID")
    private Long warehouseId;
    
    @Schema(description = "法人主体ID")
    private Long legalEntityId;
    
    @Schema(description = "订单类型")
    private String orderType = "ONLINE";
    
    @Schema(description = "订单日期")
    private LocalDateTime orderDate;
    
    @Schema(description = "总金额")
    private BigDecimal totalAmount;
    
    @Schema(description = "实付金额")
    private BigDecimal payAmount;
    
    @Schema(description = "运费")
    private BigDecimal freight;
    
    @Schema(description = "收货人")
    private String receiverName;
    
    @Schema(description = "联系电话")
    private String receiverPhone;
    
    @Schema(description = "收货地址")
    private String receiverAddress;
    
    @Schema(description = "备注")
    private String remark;
    
    @Schema(description = "订单明细")
    private List<OrderPushItem> details;
    
    @Data
    @Schema(description = "订单明细项")
    public static class OrderPushItem {
        @Schema(description = "商品ID")
        private Long productId;
        
        @Schema(description = "商品编码")
        private String productCode;
        
        @Schema(description = "商品名称")
        private String productName;
        
        @Schema(description = "数量")
        private Integer quantity;
        
        @Schema(description = "单价")
        private BigDecimal price;
        
        @Schema(description = "金额")
        private BigDecimal amount;
    }
}
