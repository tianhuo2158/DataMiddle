package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.UserCoupon;

import java.util.List;

/**
 * 用户优惠券 Service 接口
 */
public interface UserCouponService {
    
    /**
     * 领取优惠券
     */
    void receive(Long userId, Long couponId);
    
    /**
     * 积分兑换优惠券
     */
    void exchange(Long userId, Long couponId);
    
    /**
     * 使用优惠券
     */
    void use(Long id, String orderNo);
    
    /**
     * 使用优惠券（别名方法）
     */
    default void useCoupon(Long id, String orderNo) {
        use(id, orderNo);
    }
    
    /**
     * 退回优惠券（取消订单时）
     */
    void refundCoupon(Long userCouponId);
    
    /**
     * 根据ID查询
     */
    UserCoupon getById(Long id);
    
    /**
     * 分页查询用户优惠券
     */
    Page<UserCoupon> pageByUserId(Long current, Long size, Long userId, String status);
    
    /**
     * 获取用户可用优惠券
     */
    List<UserCoupon> getAvailableList(Long userId);
}
