package com.platform.module.multiwarehouse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 智能路由响应DTO（Phase E）
 */
@Data
@Schema(description = "智能路由响应")
public class SmartRoutingResponse {

    @Schema(description = "路由是否成功")
    private Boolean success;

    @Schema(description = "是否需要拆单（多仓发货）")
    private Boolean needSplit;

    @Schema(description = "路由策略说明")
    private String routingStrategy;

    @Schema(description = "推荐仓库列表（按路由得分降序）")
    private List<WarehouseCandidate> candidates;

    @Schema(description = "最优路由方案（取candidates第一条）")
    private WarehouseCandidate bestCandidate;

    @Schema(description = "失败原因")
    private String errorMessage;

    @Data
    @Schema(description = "仓库候选")
    public static class WarehouseCandidate {

        @Schema(description = "仓库ID")
        private Long warehouseId;

        @Schema(description = "仓库编码")
        private String warehouseCode;

        @Schema(description = "仓库名称")
        private String warehouseName;

        @Schema(description = "仓库分类: FORWARD/PHYSICAL/VIRTUAL/TRANSIT")
        private String warehouseCategory;

        @Schema(description = "虚拟仓类型（仅虚拟仓有）")
        private String virtualType;

        @Schema(description = "与收货地址的距离(km)，前置仓有值，总仓为null")
        private Double distanceKm;

        @Schema(description = "是否在服务半径内")
        private Boolean inServiceRadius;

        @Schema(description = "服务半径(km)")
        private Integer serviceRadius;

        @Schema(description = "综合路由得分（越高越优先）")
        private Double routingScore;

        @Schema(description = "得分说明")
        private String scoreReason;

        @Schema(description = "可分配商品列表")
        private List<ProductAllocation> allocations;

        @Schema(description = "是否能满足全部需求")
        private Boolean canFulfillAll;
    }

    @Data
    @Schema(description = "商品分配结果")
    public static class ProductAllocation {

        @Schema(description = "商品ID")
        private Long productId;

        @Schema(description = "商品名称")
        private String productName;

        @Schema(description = "需求数量")
        private Integer required;

        @Schema(description = "可分配数量")
        private Integer allocated;

        @Schema(description = "仓库可用库存")
        private Integer available;

        @Schema(description = "是否满足需求")
        private Boolean fulfilled;
    }
}
