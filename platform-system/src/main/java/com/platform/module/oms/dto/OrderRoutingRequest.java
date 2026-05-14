package com.platform.module.oms.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 订单路由请求DTO
 */
@Data
@Schema(description = "订单路由请求")
public class OrderRoutingRequest {
    
    @Schema(description = "OMS订单ID")
    private Long omsOrderId;
    
    @Schema(description = "商品编码列表")
    private List<String> productCodes;
    
    @Schema(description = "收货地址-省")
    private String receiverProvince;
    
    @Schema(description = "收货地址-市")
    private String receiverCity;
    
    @Schema(description = "收货地址-区")
    private String receiverDistrict;
    
    @Schema(description = "订单总重量(kg)")
    private Double totalWeight;
    
    @Schema(description = "收货地址经度（用于精确距离计算）")
    private Double receiverLongitude;

    @Schema(description = "收货地址纬度（用于精确距离计算）")
    private Double receiverLatitude;

    @Schema(description = "业务场景: NORMAL=普通订单, SECKILL=秒杀, PRESALE=预售, FESTIVAL=节日大促, CAMPAIGN=大促活动")
    private String businessScene = "NORMAL";

    @Schema(description = "是否强制路由")
    private Boolean forceRouting = false;
}
