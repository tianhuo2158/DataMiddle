package com.platform.module.mall.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 积分兑换请求DTO
 *
 * @author Platform
 * @date 2026-02-07
 */
@Data
public class PointsExchangeRequest {
    
    /**
     * 商品ID
     */
    @NotNull(message = "Product ID cannot be empty")
    private Long productId;
    
    /**
     * 收货地址ID（可选）
     */
    private Long addressId;
    
    /**
     * 收货人（必填）
     */
    @NotNull(message = "Receiver name cannot be empty")
    private String receiverName;
    
    /**
     * 联系电话（必填）
     */
    @NotNull(message = "Receiver phone cannot be empty")
    private String receiverPhone;
    
    /**
     * 收货地址（必填）
     */
    @NotNull(message = "Receiver address cannot be empty")
    private String receiverAddress;
    
    /**
     * 备注
     */
    private String remark;
}
