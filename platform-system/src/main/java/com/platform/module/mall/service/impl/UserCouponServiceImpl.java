package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.mall.entity.CouponTemplate;
import com.platform.module.mall.entity.UserCoupon;
import com.platform.module.mall.mapper.UserCouponMapper;
import com.platform.module.mall.service.CouponTemplateService;
import com.platform.module.mall.service.MemberPointsService;
import com.platform.module.mall.service.UserCouponService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户优惠券 Service 实现类
 */
@Slf4j
@Service
public class UserCouponServiceImpl extends ServiceImpl<UserCouponMapper, UserCoupon> implements UserCouponService {

    @Autowired
    private CouponTemplateService couponTemplateService;
    
    @Autowired
    private MemberPointsService memberPointsService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void receive(Long userId, Long couponId) {
        CouponTemplate template = couponTemplateService.getById(couponId);
        if (template == null) {
            throw new BusinessException("优惠券不存在");
        }
        
        if (template.getStatus() != 1) {
            throw new BusinessException("优惠券已下架");
        }
        
        // 检查是否已领取
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, userId)
               .eq(UserCoupon::getTemplateId, couponId);
        if (baseMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("已经领取过该优惠券");
        }
        
        // 创建用户优惠券
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setTemplateId(couponId);
        userCoupon.setCouponName(template.getCouponName());
        userCoupon.setCouponType(template.getCouponType());
        userCoupon.setDiscountAmount(template.getDiscountAmount());
        userCoupon.setDiscountRate(template.getDiscountRate());
        userCoupon.setMinAmount(template.getMinAmount());
        userCoupon.setUseStatus(0);
        userCoupon.setStartTime(template.getStartTime());
        userCoupon.setEndTime(template.getEndTime());
        userCoupon.setReceiveSource("MANUAL");
        baseMapper.insert(userCoupon);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void exchange(Long userId, Long couponId) {
        CouponTemplate template = couponTemplateService.getById(couponId);
        if (template == null) {
            throw new BusinessException("优惠券不存在");
        }
        
        if (template.getStatus() != 1) {
            throw new BusinessException("优惠券已下架");
        }
        
        if (!"EXCHANGE".equals(template.getCouponType())) {
            throw new BusinessException("该优惠券不支持积分兑换");
        }
        
        if (template.getExchangePoints() == null || template.getExchangePoints() <= 0) {
            throw new BusinessException("该优惠券未设置兑换积分");
        }
        
        // 扣减积分
        memberPointsService.exchange(userId, template.getExchangePoints(), template.getCouponName());
        
        // 创建用户优惠券
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setTemplateId(couponId);
        userCoupon.setCouponName(template.getCouponName());
        userCoupon.setCouponType(template.getCouponType());
        userCoupon.setDiscountAmount(template.getDiscountAmount());
        userCoupon.setDiscountRate(template.getDiscountRate());
        userCoupon.setMinAmount(template.getMinAmount());
        userCoupon.setUseStatus(0);
        userCoupon.setStartTime(template.getStartTime());
        userCoupon.setEndTime(template.getEndTime());
        userCoupon.setReceiveSource("EXCHANGE");
        baseMapper.insert(userCoupon);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void use(Long id, String orderNo) {
        UserCoupon userCoupon = baseMapper.selectById(id);
        if (userCoupon == null) {
            throw new BusinessException("优惠券不存在");
        }
        
        if (userCoupon.getUseStatus() != 0) {
            throw new BusinessException("优惠券不可用");
        }
        
        if (userCoupon.getEndTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("优惠券已过期");
        }
        
        // 更新状态
        userCoupon.setUseStatus(1);
        try {
            userCoupon.setOrderId(Long.parseLong(orderNo));
        } catch (NumberFormatException e) {
            // orderNo不是数字时，忽略
        }
        userCoupon.setUseTime(LocalDateTime.now());
        baseMapper.updateById(userCoupon);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refundCoupon(Long userCouponId) {
        UserCoupon userCoupon = baseMapper.selectById(userCouponId);
        if (userCoupon == null) {
            log.warn("退回优惠券失败：优惠券不存在，ID={}", userCouponId);
            return;
        }
        
        if (userCoupon.getUseStatus() != 1) {
            log.warn("退回优惠券失败：优惠券状态不是已使用，ID={}", userCouponId);
            return;
        }
        
        // 退回：重置为未使用状态
        userCoupon.setUseStatus(0);
        userCoupon.setOrderId(null);
        userCoupon.setUseTime(null);
        baseMapper.updateById(userCoupon);
        log.info("优惠券退回成功，ID={}", userCouponId);
    }

    @Override
    public UserCoupon getById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public Page<UserCoupon> pageByUserId(Long current, Long size, Long userId, String status) {
        Page<UserCoupon> page = new Page<>(current, size);
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(UserCoupon::getUserId, userId);
        if (StringUtils.hasText(status)) {
            try {
                Integer useStatus = Integer.parseInt(status);
                wrapper.eq(UserCoupon::getUseStatus, useStatus);
            } catch (NumberFormatException e) {
                // 忽略无效的status
            }
        }
        
        wrapper.orderByDesc(UserCoupon::getCreateTime);
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public List<UserCoupon> getAvailableList(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, userId)
               .eq(UserCoupon::getUseStatus, 0)
               .gt(UserCoupon::getEndTime, now)
               .orderByAsc(UserCoupon::getEndTime);
        return baseMapper.selectList(wrapper);
    }
}
