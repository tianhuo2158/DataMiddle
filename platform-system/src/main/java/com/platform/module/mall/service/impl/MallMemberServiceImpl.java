package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.dto.MemberInfoVO;
import com.platform.module.mall.dto.MemberUpdateRequest;
import com.platform.module.mall.entity.MallMember;
import com.platform.module.mall.entity.MallMemberAddress;
import com.platform.module.mall.entity.MallMemberPoints;
import com.platform.module.mall.entity.MallOrder;
import com.platform.module.mall.mapper.MallMemberAddressMapper;
import com.platform.module.mall.mapper.MallMemberMapper;
import com.platform.module.mall.mapper.MallMemberPointsMapper;
import com.platform.module.mall.mapper.MallOrderMapper;
import com.platform.module.mall.service.IMallMemberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 会员服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallMemberServiceImpl extends ServiceImpl<MallMemberMapper, MallMember> implements IMallMemberService {
    
    private final MallMemberMapper memberMapper;
    private final MallMemberPointsMapper pointsMapper;
    private final MallMemberAddressMapper addressMapper;
    private final MallOrderMapper orderMapper;
    
    @Override
    public MemberInfoVO getMemberInfo(Long userId) {
        log.info("获取会员信息: userId={}", userId);
        
        MallMember member = memberMapper.selectById(userId);
        log.info("查询结果: member={}", member);
        
        if (member == null) {
            log.error("会员不存在: userId={}", userId);
            // 尝试不使用逻辑删除查询
            LambdaQueryWrapper<MallMember> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MallMember::getId, userId);
            member = memberMapper.selectOne(wrapper);
            log.info("不带逻辑删除查询结果: member={}", member);
            
            if (member == null) {
                throw new RuntimeException("会员不存在");
            }
        }
        
        // 统计订单数量
        Map<Integer, Long> orderCounts = countOrdersByStatus(userId);
        
        MemberInfoVO vo = new MemberInfoVO();
        vo.setId(member.getId());
        vo.setOpenid(member.getOpenid());
        vo.setNickname(member.getNickname());
        vo.setAvatarUrl(member.getAvatarUrl());
        vo.setGender(member.getGender());
        vo.setPhone(member.getPhone());
        vo.setMemberLevel(member.getMemberLevel());
        vo.setMemberLevelText(getMemberLevelText(member.getMemberLevel()));
        vo.setTotalPoints(member.getTotalPoints());
        vo.setAvailablePoints(member.getAvailablePoints());
        vo.setUsedPoints(member.getUsedPoints());
        vo.setTotalOrders(member.getTotalOrders());
        vo.setTotalAmount(member.getTotalAmount());
        vo.setPendingPaymentCount(orderCounts.getOrDefault(1, 0L)); // 待支付
        vo.setPendingShipmentCount(orderCounts.getOrDefault(2, 0L)); // 待发货
        vo.setPendingReceiptCount(orderCounts.getOrDefault(3, 0L)); // 待收货
        vo.setCurrentBalance(member.getCurrentBalance());
        vo.setFrozenBalance(java.math.BigDecimal.ZERO); // 暂不使用冻结功能
        vo.setTotalRecharge(member.getTotalRecharge());
        
        return vo;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateMemberInfo(MemberUpdateRequest request, Long userId) {
        log.info("更新会员信息: userId={}", userId);
        
        MallMember member = memberMapper.selectById(userId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        
        if (request.getNickname() != null) {
            member.setNickname(request.getNickname());
        }
        if (request.getAvatarUrl() != null) {
            member.setAvatarUrl(request.getAvatarUrl());
        }
        if (request.getGender() != null) {
            member.setGender(request.getGender());
        }
        if (request.getPhone() != null) {
            member.setPhone(request.getPhone());
        }
        
        int result = memberMapper.updateById(member);
        return result > 0;
    }
    
    @Override
    public Integer getAvailablePoints(Long userId) {
        MallMember member = memberMapper.selectById(userId);
        return member != null ? member.getAvailablePoints() : 0;
    }
    
    @Override
    public Page<MallMemberPoints> getPointsHistory(Page<MallMemberPoints> page, Long userId) {
        LambdaQueryWrapper<MallMemberPoints> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberPoints::getUserId, userId)
               .orderByDesc(MallMemberPoints::getCreateTime);
        
        return pointsMapper.selectPage(page, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addPoints(Long userId, Integer points, String reason, String sourceType, Long sourceId) {
        log.info("增加积分: userId={}, points={}, reason={}", userId, points, reason);
        
        if (points <= 0) {
            throw new RuntimeException("积分必须大于0");
        }
        
        // 更新会员积分
        MallMember member = memberMapper.selectById(userId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        
        member.setTotalPoints(member.getTotalPoints() + points);
        member.setAvailablePoints(member.getAvailablePoints() + points);
        memberMapper.updateById(member);
        
        // 记录积分明细
        MallMemberPoints pointsRecord = new MallMemberPoints();
        pointsRecord.setUserId(userId);
        pointsRecord.setOpenid(member.getOpenid());
        pointsRecord.setPoints(points);
        pointsRecord.setType(1); // 增加
        pointsRecord.setReason(reason);
        pointsRecord.setSourceType(sourceType);
        pointsRecord.setSourceId(sourceId);
        pointsRecord.setBalanceBefore(member.getAvailablePoints() - points);
        pointsRecord.setBalanceAfter(member.getAvailablePoints());
        
        pointsMapper.insert(pointsRecord);
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductPoints(Long userId, Integer points, String reason, String sourceType, Long sourceId) {
        log.info("扣减积分: userId={}, points={}, reason={}", userId, points, reason);
        
        if (points <= 0) {
            throw new RuntimeException("积分必须大于0");
        }
        
        // 更新会员积分
        MallMember member = memberMapper.selectById(userId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        
        if (member.getAvailablePoints() < points) {
            throw new RuntimeException("积分不足");
        }
        
        member.setAvailablePoints(member.getAvailablePoints() - points);
        member.setUsedPoints(member.getUsedPoints() + points);
        memberMapper.updateById(member);
        
        // 记录积分明细
        MallMemberPoints pointsRecord = new MallMemberPoints();
        pointsRecord.setUserId(userId);
        pointsRecord.setOpenid(member.getOpenid());
        pointsRecord.setPoints(points);
        pointsRecord.setType(2); // 扣减
        pointsRecord.setReason(reason);
        pointsRecord.setSourceType(sourceType);
        pointsRecord.setSourceId(sourceId);
        pointsRecord.setBalanceBefore(member.getAvailablePoints() + points);
        pointsRecord.setBalanceAfter(member.getAvailablePoints());
        
        pointsMapper.insert(pointsRecord);
        
        return true;
    }
    
    // ==================== 收货地址管理 ====================
    
    @Override
    public List<MallMemberAddress> getAddressList(Long userId) {
        LambdaQueryWrapper<MallMemberAddress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberAddress::getUserId, userId)
               .orderByDesc(MallMemberAddress::getIsDefault)
               .orderByDesc(MallMemberAddress::getCreateTime);
        
        return addressMapper.selectList(wrapper);
    }
    
    @Override
    public MallMemberAddress getDefaultAddress(Long userId) {
        LambdaQueryWrapper<MallMemberAddress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberAddress::getUserId, userId)
               .eq(MallMemberAddress::getIsDefault, true)
               .last("LIMIT 1");
        
        MallMemberAddress address = addressMapper.selectOne(wrapper);
        
        // 如果没有默认地址，返回第一个地址
        if (address == null) {
            wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MallMemberAddress::getUserId, userId)
                   .orderByDesc(MallMemberAddress::getCreateTime)
                   .last("LIMIT 1");
            address = addressMapper.selectOne(wrapper);
        }
        
        return address;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addAddress(MallMemberAddress address, Long userId) {
        log.info("添加收货地址: userId={}", userId);
        
        MallMember member = memberMapper.selectById(userId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        
        address.setUserId(userId);
        address.setOpenid(member.getOpenid());
        
        // 如果设置为默认地址，先取消其他默认地址
        if (Boolean.TRUE.equals(address.getIsDefault())) {
            LambdaUpdateWrapper<MallMemberAddress> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(MallMemberAddress::getUserId, userId)
                         .set(MallMemberAddress::getIsDefault, false);
            addressMapper.update(null, updateWrapper);
        }
        
        addressMapper.insert(address);
        return address.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAddress(MallMemberAddress address, Long userId) {
        log.info("更新收货地址: addressId={}, userId={}", address.getId(), userId);
        
        // 验证地址归属
        MallMemberAddress existingAddress = addressMapper.selectById(address.getId());
        if (existingAddress == null || !existingAddress.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在或无权限");
        }
        
        // 如果设置为默认地址，先取消其他默认地址
        if (Boolean.TRUE.equals(address.getIsDefault())) {
            LambdaUpdateWrapper<MallMemberAddress> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(MallMemberAddress::getUserId, userId)
                         .ne(MallMemberAddress::getId, address.getId())
                         .set(MallMemberAddress::getIsDefault, false);
            addressMapper.update(null, updateWrapper);
        }
        
        int result = addressMapper.updateById(address);
        return result > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteAddress(Long addressId, Long userId) {
        log.info("删除收货地址: addressId={}, userId={}", addressId, userId);
        
        // 验证地址归属
        MallMemberAddress address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在或无权限");
        }
        
        int result = addressMapper.deleteById(addressId);
        return result > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setDefaultAddress(Long addressId, Long userId) {
        log.info("设置默认地址: addressId={}, userId={}", addressId, userId);
        
        // 验证地址归属
        MallMemberAddress address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在或无权限");
        }
        
        // 取消其他默认地址
        LambdaUpdateWrapper<MallMemberAddress> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(MallMemberAddress::getUserId, userId)
                     .set(MallMemberAddress::getIsDefault, false);
        addressMapper.update(null, updateWrapper);
        
        // 设置当前地址为默认
        address.setIsDefault(true);
        int result = addressMapper.updateById(address);
        
        return result > 0;
    }
    
    /**
     * 获取会员等级文本
     */
    private String getMemberLevelText(Integer memberLevel) {
        switch (memberLevel) {
            case 1: return "普通会员";
            case 2: return "银卡会员";
            case 3: return "金卡会员";
            case 4: return "钻卡会员";
            default: return "未知";
        }
    }
    
    /**
     * 统计各状态订单数量
     */
    private Map<Integer, Long> countOrdersByStatus(Long userId) {
        // 查询订单表统计各状态订单数量
        LambdaQueryWrapper<MallOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallOrder::getUserId, userId);
        
        // 待支付订单（status="PENDING"）
        Long pendingPay = orderMapper.selectCount(
            new LambdaQueryWrapper<MallOrder>()
                .eq(MallOrder::getUserId, userId)
                .eq(MallOrder::getStatus, "PENDING")
        );
        
        // 待发货订单（status="PAID"）
        Long pendingShip = orderMapper.selectCount(
            new LambdaQueryWrapper<MallOrder>()
                .eq(MallOrder::getUserId, userId)
                .eq(MallOrder::getStatus, "PAID")
        );
        
        // 待收货订单（status="SHIPPED"）
        Long pendingReceipt = orderMapper.selectCount(
            new LambdaQueryWrapper<MallOrder>()
                .eq(MallOrder::getUserId, userId)
                .eq(MallOrder::getStatus, "SHIPPED")
        );
        
        return Map.of(
                1, pendingPay,      // 待支付
                2, pendingShip,     // 待发货
                3, pendingReceipt   // 待收货
        );
    }
}
