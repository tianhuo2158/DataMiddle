package com.platform.module.oms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单路由结果DTO
 */
@Data
@Schema(description = "订单路由结果")
public class OrderRoutingResult {
    
    @Schema(description = "是否路由成功")
    private Boolean success;
    
    @Schema(description = "路由仓库ID")
    private Long warehouseId;
    
    @Schema(description = "路由仓库编码")
    private String warehouseCode;
    
    @Schema(description = "路由仓库名称")
    private String warehouseName;
    
    @Schema(description = "路由法人主体ID")
    private Long legalEntityId;
    
    @Schema(description = "路由原因")
    private String routingReason;
    
    @Schema(description = "预计运费")
    private BigDecimal estimatedFreight;
    
    @Schema(description = "预计距离(km)")
    private Double estimatedDistance;
    
    @Schema(description = "路由得分")
    private Double routingScore;
    
    @Schema(description = "备选仓库列表")
    private List<WarehouseCandidate> alternatives;
    
    @Schema(description = "失败原因")
    private String errorMessage;
    
    @Data
    @Schema(description = "备选仓库")
    public static class WarehouseCandidate {
        private Long warehouseId;
        private String warehouseName;
        private Double distance;
        private BigDecimal freight;
        private Double score;
        private Boolean hasStock;
    }
}
