package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.MallMember;
import com.platform.module.mall.entity.MallMemberCoupon;
import com.platform.module.mall.entity.MallMemberCouponReceive;
import com.platform.module.mall.mapper.MallMemberCouponMapper;
import com.platform.module.mall.mapper.MallMemberCouponReceiveMapper;
import com.platform.module.mall.mapper.MallMemberMapper;
import com.platform.module.mall.service.IMallMemberCouponReceiveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Member Coupon Receive Service Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallMemberCouponReceiveServiceImpl implements IMallMemberCouponReceiveService {

    private final MallMemberCouponReceiveMapper receiveMapper;
    private final MallMemberCouponMapper couponMapper;
    private final MallMemberMapper memberMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean receiveCoupon(Long memberId, Long couponId, String receiveSource) {
        // Get coupon info
        MallMemberCoupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            log.warn("Coupon not found or inactive: {}", couponId);
            return false;
        }

        // Check validity period
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getStartDate()) || now.isAfter(coupon.getEndDate())) {
            log.warn("Coupon not in valid period: {}", couponId);
            return false;
        }

        // Check total quantity
        if (coupon.getTotalQuantity() != null && coupon.getTotalQuantity() > 0) {
            if (coupon.getReceivedQuantity() >= coupon.getTotalQuantity()) {
                log.warn("Coupon sold out: {}", couponId);
                return false;
            }
        }

        // Check per-user limit
        LambdaQueryWrapper<MallMemberCouponReceive> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberCouponReceive::getMemberId, memberId)
               .eq(MallMemberCouponReceive::getCouponId, couponId);
        long receivedCount = receiveMapper.selectCount(wrapper);
        
        if (receivedCount >= coupon.getMaxPerUser()) {
            log.warn("Member has reached max receive limit: memberId={}, couponId={}", memberId, couponId);
            return false;
        }

        // Get member info
        MallMember member = memberMapper.selectById(memberId);
        if (member == null) {
            log.warn("Member not found: {}", memberId);
            return false;
        }

        // Calculate valid period
        LocalDateTime validStart = now;
        LocalDateTime validEnd;
        if (coupon.getValidDays() != null && coupon.getValidDays() > 0) {
            validEnd = now.plusDays(coupon.getValidDays());
        } else {
            validEnd = coupon.getEndDate();
        }

        // Create receive record
        MallMemberCouponReceive receive = new MallMemberCouponReceive();
        receive.setGroupCode("JT001");
        receive.setMemberId(memberId);
        receive.setMemberName(member.getNickname());
        receive.setCouponId(couponId);
        receive.setCouponCode(coupon.getCouponCode());
        receive.setCouponName(coupon.getCouponName());
        receive.setReceiveCode("RC-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        receive.setReceiveSource(receiveSource);
        receive.setReceiveDate(now);
        receive.setValidStartDate(validStart);
        receive.setValidEndDate(validEnd);
        receive.setStatus(1); // 1=Unused

        // Update coupon statistics
        coupon.setReceivedQuantity(coupon.getReceivedQuantity() + 1);
        couponMapper.updateById(coupon);

        return receiveMapper.insert(receive) > 0;
    }

    @Override
    public Page<MallMemberCouponReceive> getMyCoupons(Long memberId, Integer status, Integer pageNum, Integer pageSize) {
        Page<MallMemberCouponReceive> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MallMemberCouponReceive> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberCouponReceive::getMemberId, memberId);
        
        if (status != null) {
            wrapper.eq(MallMemberCouponReceive::getStatus, status);
        }
        
        wrapper.orderByDesc(MallMemberCouponReceive::getReceiveDate);
        return receiveMapper.selectPage(page, wrapper);
    }

    @Override
    public List<MallMemberCouponReceive> getAvailableForOrder(Long memberId, String productIds, BigDecimal totalAmount) {
        LambdaQueryWrapper<MallMemberCouponReceive> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberCouponReceive::getMemberId, memberId)
               .eq(MallMemberCouponReceive::getStatus, 1) // Unused
               .le(MallMemberCouponReceive::getValidStartDate, LocalDateTime.now())
               .ge(MallMemberCouponReceive::getValidEndDate, LocalDateTime.now());
        
        List<MallMemberCouponReceive> receives = receiveMapper.selectList(wrapper);
        
        // TODO: Filter by applicable products and min amount
        // This requires joining with MallMemberCoupon table
        
        return receives;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean useCoupon(Long receiveId, String orderNo) {
        MallMemberCouponReceive receive = receiveMapper.selectById(receiveId);
        if (receive == null || receive.getStatus() != 1) {
            log.warn("Coupon receive not found or already used: {}", receiveId);
            return false;
        }

        // Check validity
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(receive.getValidStartDate()) || now.isAfter(receive.getValidEndDate())) {
            log.warn("Coupon expired: {}", receiveId);
            return false;
        }

        // Update status
        receive.setStatus(2); // 2=Used
        receive.setOrderNo(orderNo);
        receive.setUseDate(now);
        
        // Update coupon statistics
        MallMemberCoupon coupon = couponMapper.selectById(receive.getCouponId());
        if (coupon != null) {
            coupon.setUsedQuantity(coupon.getUsedQuantity() + 1);
            couponMapper.updateById(coupon);
        }

        return receiveMapper.updateById(receive) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean returnCoupon(String orderNo) {
        LambdaUpdateWrapper<MallMemberCouponReceive> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(MallMemberCouponReceive::getOrderNo, orderNo)
               .eq(MallMemberCouponReceive::getStatus, 2) // Used
               .set(MallMemberCouponReceive::getStatus, 1) // Return to Unused
               .set(MallMemberCouponReceive::getOrderNo, null)
               .set(MallMemberCouponReceive::getUseDate, null);
        
        int updated = receiveMapper.update(null, wrapper);
        
        // Update coupon statistics
        if (updated > 0) {
            LambdaQueryWrapper<MallMemberCouponReceive> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MallMemberCouponReceive::getOrderNo, orderNo);
            List<MallMemberCouponReceive> receives = receiveMapper.selectList(queryWrapper);
            
            for (MallMemberCouponReceive receive : receives) {
                MallMemberCoupon coupon = couponMapper.selectById(receive.getCouponId());
                if (coupon != null && coupon.getUsedQuantity() > 0) {
                    coupon.setUsedQuantity(coupon.getUsedQuantity() - 1);
                    couponMapper.updateById(coupon);
                }
            }
        }
        
        return updated > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int expireCoupons() {
        LambdaUpdateWrapper<MallMemberCouponReceive> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(MallMemberCouponReceive::getStatus, 1) // Unused
               .lt(MallMemberCouponReceive::getValidEndDate, LocalDateTime.now())
               .set(MallMemberCouponReceive::getStatus, 3); // 3=Expired
        
        return receiveMapper.update(null, wrapper);
    }

    @Override
    public MallMemberCouponReceive getByReceiveCode(String receiveCode) {
        LambdaQueryWrapper<MallMemberCouponReceive> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberCouponReceive::getReceiveCode, receiveCode);
        return receiveMapper.selectOne(wrapper);
    }
}
