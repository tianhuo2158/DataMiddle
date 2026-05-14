package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.MallMember;
import com.platform.module.mall.entity.MallMemberPointsLog;
import com.platform.module.mall.mapper.MallMemberMapper;
import com.platform.module.mall.mapper.MallMemberPointsLogMapper;
import com.platform.module.mall.service.IMallMemberPointsLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Member Points Log Service Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallMemberPointsLogServiceImpl implements IMallMemberPointsLogService {

    private final MallMemberPointsLogMapper pointsLogMapper;
    private final MallMemberMapper memberMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addPoints(Long memberId, String orderNo, Integer points, String reason) {
        if (points <= 0) {
            log.warn("Points must be positive: {}", points);
            return false;
        }

        // Get member info
        MallMember member = memberMapper.selectById(memberId);
        if (member == null) {
            log.warn("Member not found: {}", memberId);
            return false;
        }

        // Create log
        MallMemberPointsLog log = new MallMemberPointsLog();
        log.setGroupCode("JT001");
        log.setMemberId(memberId);
        log.setMemberName(member.getNickname());
        log.setOrderNo(orderNo);
        log.setPointsChange(points);
        log.setPointsBefore(member.getAvailablePoints() != null ? member.getAvailablePoints() : 0);
        log.setPointsAfter(log.getPointsBefore() + points);
        log.setChangeType("ORDER");
        log.setChangeReason(reason);

        // Update member points
        member.setTotalPoints((member.getTotalPoints() != null ? member.getTotalPoints() : 0) + points);
        member.setAvailablePoints(log.getPointsAfter());
        memberMapper.updateById(member);

        return pointsLogMapper.insert(log) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductPoints(Long memberId, String orderNo, Integer points, String changeType, String reason) {
        if (points <= 0) {
            log.warn("Points must be positive: {}", points);
            return false;
        }

        // Get member info
        MallMember member = memberMapper.selectById(memberId);
        if (member == null) {
            log.warn("Member not found: {}", memberId);
            return false;
        }

        // Check balance
        Integer available = member.getAvailablePoints() != null ? member.getAvailablePoints() : 0;
        if (available < points) {
            log.warn("Insufficient points. Available: {}, Required: {}", available, points);
            return false;
        }

        // Create log
        MallMemberPointsLog log = new MallMemberPointsLog();
        log.setGroupCode("JT001");
        log.setMemberId(memberId);
        log.setMemberName(member.getNickname());
        log.setOrderNo(orderNo);
        log.setPointsChange(-points);
        log.setPointsBefore(available);
        log.setPointsAfter(available - points);
        log.setChangeType(changeType);
        log.setChangeReason(reason);

        // Update member points
        member.setAvailablePoints(log.getPointsAfter());
        member.setUsedPoints((member.getUsedPoints() != null ? member.getUsedPoints() : 0) + points);
        memberMapper.updateById(member);

        return pointsLogMapper.insert(log) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean manualAdjust(Long memberId, Integer pointsChange, Long operatorId, String operatorName, String reason) {
        // Get member info
        MallMember member = memberMapper.selectById(memberId);
        if (member == null) {
            log.warn("Member not found: {}", memberId);
            return false;
        }

        Integer available = member.getAvailablePoints() != null ? member.getAvailablePoints() : 0;
        
        // Check if deduction is valid
        if (pointsChange < 0 && available < Math.abs(pointsChange)) {
            log.warn("Insufficient points for deduction. Available: {}, Required: {}", available, Math.abs(pointsChange));
            return false;
        }

        // Create log
        MallMemberPointsLog log = new MallMemberPointsLog();
        log.setGroupCode("JT001");
        log.setMemberId(memberId);
        log.setMemberName(member.getNickname());
        log.setPointsChange(pointsChange);
        log.setPointsBefore(available);
        log.setPointsAfter(available + pointsChange);
        log.setChangeType("MANUAL");
        log.setChangeReason(reason);
        log.setOperatorId(operatorId);
        log.setOperatorName(operatorName);

        // Update member points
        member.setAvailablePoints(log.getPointsAfter());
        if (pointsChange > 0) {
            member.setTotalPoints((member.getTotalPoints() != null ? member.getTotalPoints() : 0) + pointsChange);
        } else {
            member.setUsedPoints((member.getUsedPoints() != null ? member.getUsedPoints() : 0) + Math.abs(pointsChange));
        }
        memberMapper.updateById(member);

        return pointsLogMapper.insert(log) > 0;
    }

    @Override
    public Page<MallMemberPointsLog> getByMemberId(Long memberId, Integer pageNum, Integer pageSize) {
        Page<MallMemberPointsLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MallMemberPointsLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberPointsLog::getMemberId, memberId)
               .orderByDesc(MallMemberPointsLog::getCreateTime);
        return pointsLogMapper.selectPage(page, wrapper);
    }

    @Override
    public List<MallMemberPointsLog> getByOrderNo(String orderNo) {
        LambdaQueryWrapper<MallMemberPointsLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberPointsLog::getOrderNo, orderNo);
        return pointsLogMapper.selectList(wrapper);
    }

    @Override
    public Integer getTotalPointsByMember(Long memberId) {
        LambdaQueryWrapper<MallMemberPointsLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberPointsLog::getMemberId, memberId)
               .gt(MallMemberPointsLog::getPointsChange, 0);
        
        List<MallMemberPointsLog> logs = pointsLogMapper.selectList(wrapper);
        return logs.stream()
                   .mapToInt(MallMemberPointsLog::getPointsChange)
                   .sum();
    }
}
