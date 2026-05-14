package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.MallMemberCoupon;

import java.util.List;

/**
 * Member Coupon Service
 */
public interface IMallMemberCouponService {
    
    /**
     * Get all available coupons (for member to receive)
     */
    List<MallMemberCoupon> getAvailableCoupons(Long memberId, Integer memberLevel);
    
    /**
     * Get coupon by ID
     */
    MallMemberCoupon getById(Long id);
    
    /**
     * Get coupon by code
     */
    MallMemberCoupon getByCode(String couponCode);
    
    /**
     * Paginated query
     */
    Page<MallMemberCoupon> page(Integer pageNum, Integer pageSize, String couponName, String couponType);
    
    /**
     * Create coupon
     */
    boolean create(MallMemberCoupon coupon);
    
    /**
     * Update coupon
     */
    boolean update(MallMemberCoupon coupon);
    
    /**
     * Delete coupon
     */
    boolean deleteById(Long id);
    
    /**
     * Enable/Disable coupon
     */
    boolean updateStatus(Long id, Integer status);
}
