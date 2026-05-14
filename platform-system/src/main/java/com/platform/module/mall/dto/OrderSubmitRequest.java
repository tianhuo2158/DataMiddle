package com.platform.module.mall.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 订单提交请求
 */
@Data
public class OrderSubmitRequest {
    
    /**
     * 购物车ID列表（从购物车下单）
     */
    private List<Long> cartIds;
    
    /**
     * 商品列表（直接购买）
     */
    private List<OrderItem> items;
    
    /**
     * 收货地址ID
     */
    @NotNull(message = "收货地址不能为空")
    private Long addressId;
    
    /**
     * 使用积分
     */
    private Integer usePoints;
    
    /**
     * 优惠券ID（可选）
     */
    private Long couponId;
    
    /**
     * 买家留言
     */
    private String buyerMessage;
    
    /**
     * 订单商品项
     */
    @Data
    public static class OrderItem {
        private Long productId;
        private String productCode;
        private String specification;
        private Integer quantity;
    }
}
