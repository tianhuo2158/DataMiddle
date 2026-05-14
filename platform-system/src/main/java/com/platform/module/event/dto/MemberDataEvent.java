package com.platform.module.event.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 会员数据推送事件（给CRM做RFM分析）
 * 
 * @author platform
 * @since 2026-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberDataEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 事件ID
     */
    private String eventId;
    
    /**
     * 事件类型：ORDER_COMPLETE-订单完成, MEMBER_UPDATE-会员信息更新
     */
    private String eventType;
    
    /**
     * 客户ID
     */
    private Long customerId;
    
    /**
     * 客户编码
     */
    private String customerCode;
    
    /**
     * 客户名称
     */
    private String customerName;
    
    /**
     * 手机号
     */
    private String mobile;
    
    /**
     * 会员等级
     */
    private String memberLevel;
    
    /**
     * 订单号（如果是订单完成事件）
     */
    private String orderNo;
    
    /**
     * 订单金额
     */
    private BigDecimal orderAmount;
    
    /**
     * 订单时间
     */
    private LocalDateTime orderTime;
    
    /**
     * 购买商品列表
     */
    private List<ProductItem> products;
    
    /**
     * 支付方式
     */
    private String paymentMethod;
    
    /**
     * 使用优惠券
     */
    private Boolean usedCoupon;
    
    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;
    
    /**
     * 渠道来源：MINIAPP-小程序, POS-门店, TAOBAO-淘宝等
     */
    private String channel;
    
    /**
     * 事件发生时间
     */
    private LocalDateTime eventTime;
    
    /**
     * 商品项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductItem implements Serializable {
        private Long productId;
        private String productCode;
        private String productName;
        private String category;
        private BigDecimal quantity;
        private BigDecimal price;
        private BigDecimal amount;
    }
}
