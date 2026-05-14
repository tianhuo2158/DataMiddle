package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.MallMemberCoupon;
import com.platform.module.mall.entity.MallMemberCouponReceive;
import com.platform.module.mall.mapper.MallMemberCouponMapper;
import com.platform.module.mall.mapper.MallMemberCouponReceiveMapper;
import com.platform.module.mall.service.IMallMemberCouponService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Member Coupon Service Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallMemberCouponServiceImpl implements IMallMemberCouponService {

    private final MallMemberCouponMapper couponMapper;
    private final MallMemberCouponReceiveMapper receiveMapper;

    @Override
    public List<MallMemberCoupon> getAvailableCoupons(Long memberId, Integer memberLevel) {
        // Get all active coupons
        LambdaQueryWrapper<MallMemberCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberCoupon::getStatus, 1)
               .le(MallMemberCoupon::getStartDate, LocalDateTime.now())
               .ge(MallMemberCoupon::getEndDate, LocalDateTime.now())
               .le(MallMemberCoupon::getMinLevel, memberLevel != null ? memberLevel : 0);
        
        List<MallMemberCoupon> allCoupons = couponMapper.selectList(wrapper);
        
        // Filter: check if member has reached max receive limit
        return allCoupons.stream().filter(coupon -> {
            // Check total quantity
            if (coupon.getTotalQuantity() != null && coupon.getTotalQuantity() > 0) {
                if (coupon.getReceivedQuantity() != null 
                    && coupon.getReceivedQuantity() >= coupon.getTotalQuantity()) {
                    return false;
                }
            }
            
            // Check per-user limit
            LambdaQueryWrapper<MallMemberCouponReceive> receiveWrapper = new LambdaQueryWrapper<>();
            receiveWrapper.eq(MallMemberCouponReceive::getMemberId, memberId)
                         .eq(MallMemberCouponReceive::getCouponId, coupon.getId());
            long receivedCount = receiveMapper.selectCount(receiveWrapper);
            
            return receivedCount < coupon.getMaxPerUser();
        }).collect(Collectors.toList());
    }

    @Override
    public MallMemberCoupon getById(Long id) {
        return couponMapper.selectById(id);
    }

    @Override
    public MallMemberCoupon getByCode(String couponCode) {
        LambdaQueryWrapper<MallMemberCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberCoupon::getCouponCode, couponCode);
        return couponMapper.selectOne(wrapper);
    }

    @Override
    public Page<MallMemberCoupon> page(Integer pageNum, Integer pageSize, String couponName, String couponType) {
        Page<MallMemberCoupon> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MallMemberCoupon> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(couponName)) {
            wrapper.like(MallMemberCoupon::getCouponName, couponName);
        }
        
        if (StringUtils.hasText(couponType)) {
            wrapper.eq(MallMemberCoupon::getCouponType, couponType);
        }
        
        wrapper.orderByDesc(MallMemberCoupon::getCreateTime);
        return couponMapper.selectPage(page, wrapper);
    }

    @Override
    public boolean create(MallMemberCoupon coupon) {
        coupon.setReceivedQuantity(0);
        coupon.setUsedQuantity(0);
        return couponMapper.insert(coupon) > 0;
    }

    @Override
    public boolean update(MallMemberCoupon coupon) {
        return couponMapper.updateById(coupon) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return couponMapper.deleteById(id) > 0;
    }

    @Override
    public boolean updateStatus(Long id, Integer status) {
        MallMemberCoupon coupon = new MallMemberCoupon();
        coupon.setId(id);
        coupon.setStatus(status);
        return couponMapper.updateById(coupon) > 0;
    }
}
