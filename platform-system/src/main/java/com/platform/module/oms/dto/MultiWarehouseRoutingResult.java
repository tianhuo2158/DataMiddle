package com.platform.module.oms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 多仓拆单路由结果DTO
 */
@Data
@Schema(description = "多仓拆单路由结果")
public class MultiWarehouseRoutingResult {
    
    @Schema(description = "是否需要拆单")
    private Boolean needSplit;
    
    @Schema(description = "是否路由成功")
    private Boolean success;
    
    @Schema(description = "拆单数量")
    private Integer splitCount;
    
    @Schema(description = "拆单明细列表")
    private List<SplitOrderDetail> splitOrders;
    
    @Schema(description = "总运费")
    private BigDecimal totalFreight;
    
    @Schema(description = "失败原因")
    private String errorMessage;
    
    @Data
    @Schema(description = "拆单明细")
    public static class SplitOrderDetail {
        
        @Schema(description = "子订单序号")
        private Integer orderIndex;
        
        @Schema(description = "路由仓库ID")
        private Long warehouseId;
        
        @Schema(description = "路由仓库编码")
        private String warehouseCode;
        
        @Schema(description = "路由仓库名称")
        private String warehouseName;
        
        @Schema(description = "路由法人主体ID")
        private Long legalEntityId;
        
        @Schema(description = "商品明细列表")
        private List<ProductItem> products;
        
        @Schema(description = "预计运费")
        private BigDecimal estimatedFreight;
        
        @Schema(description = "预计距离(km)")
        private Double estimatedDistance;
        
        @Schema(description = "路由原因")
        private String routingReason;
        
        @Schema(description = "路由得分")
        private Double routingScore;
    }
    
    @Data
    @Schema(description = "商品明细")
    public static class ProductItem {
        
        @Schema(description = "商品ID")
        private Long productId;
        
        @Schema(description = "商品编码")
        private String productCode;
        
        @Schema(description = "商品名称")
        private String productName;
        
        @Schema(description = "需求数量")
        private Integer requiredQuantity;
        
        @Schema(description = "可分配数量")
        private Integer allocatedQuantity;
        
        @Schema(description = "仓库可用库存")
        private Integer availableStock;
    }
}
