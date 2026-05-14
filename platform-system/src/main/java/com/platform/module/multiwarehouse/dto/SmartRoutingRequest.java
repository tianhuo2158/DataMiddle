package com.platform.module.multiwarehouse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 智能路由请求DTO（Phase E: 前置仓优先+距离路由）
 */
@Data
@Schema(description = "智能路由请求")
public class SmartRoutingRequest {

    @Schema(description = "订单ID（可选，用于日志追踪）")
    private String orderId;

    @Schema(description = "收货地址纬度", example = "39.904989")
    private Double recipientLat;

    @Schema(description = "收货地址经度", example = "116.405285")
    private Double recipientLon;

    @Schema(description = "收货城市（可选，用于展示）")
    private String recipientCity;

    @Schema(description = "商品需求列表")
    private List<ProductDemand> products;

    @Data
    @Schema(description = "商品需求项")
    public static class ProductDemand {

        @Schema(description = "商品ID")
        private Long productId;

        @Schema(description = "商品编码")
        private String productCode;

        @Schema(description = "商品名称")
        private String productName;

        @Schema(description = "需求数量")
        private Integer quantity;
    }
}
