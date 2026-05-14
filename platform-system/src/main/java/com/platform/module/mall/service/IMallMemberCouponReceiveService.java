package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.MallMemberCouponReceive;

import java.util.List;

/**
 * Member Coupon Receive Service
 */
public interface IMallMemberCouponReceiveService {
    
    /**
     * Receive coupon
     */
    boolean receiveCoupon(Long memberId, Long couponId, String receiveSource);
    
    /**
     * Get member's coupons
     */
    Page<MallMemberCouponReceive> getMyCoupons(Long memberId, Integer status, Integer pageNum, Integer pageSize);
    
    /**
     * Get available coupons for order (filter by amount, product)
     */
    List<MallMemberCouponReceive> getAvailableForOrder(Long memberId, String productIds, java.math.BigDecimal totalAmount);
    
    /**
     * Use coupon (when order is placed)
     */
    boolean useCoupon(Long receiveId, String orderNo);
    
    /**
     * Return coupon (when order is cancelled)
     */
    boolean returnCoupon(String orderNo);
    
    /**
     * Expire coupons (scheduled task)
     */
    int expireCoupons();
    
    /**
     * Get coupon by receive code
     */
    MallMemberCouponReceive getByReceiveCode(String receiveCode);
}
