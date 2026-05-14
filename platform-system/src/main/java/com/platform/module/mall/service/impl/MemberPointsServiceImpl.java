package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.mall.entity.MallMember;
import com.platform.module.mall.entity.MemberLevel;
import com.platform.module.mall.entity.MemberPoints;
import com.platform.module.mall.entity.PointsRecord;
import com.platform.module.mall.mapper.MallMemberMapper;
import com.platform.module.mall.mapper.MemberPointsMapper;
import com.platform.module.mall.service.MemberLevelService;
import com.platform.module.mall.service.MemberPointsService;
import com.platform.module.mall.service.PointsRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会员积分 Service 实现类
 */
@Slf4j
@Service
public class MemberPointsServiceImpl extends ServiceImpl<MemberPointsMapper, MemberPoints> implements MemberPointsService {

    @Autowired
    private PointsRecordService pointsRecordService;
    
    @Autowired
    private MemberLevelService memberLevelService;

    @Autowired
    private MallMemberMapper mallMemberMapper;

    @Override
    public MemberPoints getByUserId(Long userId) {
        LambdaQueryWrapper<MemberPoints> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberPoints::getUserId, userId);
        MemberPoints memberPoints = baseMapper.selectOne(wrapper);
        
        // 如果不存在，创建默认积分记录
        if (memberPoints == null) {
            memberPoints = new MemberPoints();
            memberPoints.setUserId(userId);
            memberPoints.setTotalPoints(0);
            memberPoints.setAvailablePoints(0);
            memberPoints.setFrozenPoints(0);
            memberPoints.setUsedPoints(0);
            memberPoints.setExpiredPoints(0);
            memberPoints.setLevelCode("NORMAL"); // 默认等级
            baseMapper.insert(memberPoints);
        }
        
        return memberPoints;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPoints(Long userId, Integer points, String remark) {
        MemberPoints memberPoints = getByUserId(userId);
        
        // 更新积分
        memberPoints.setTotalPoints(memberPoints.getTotalPoints() + points);
        memberPoints.setAvailablePoints(memberPoints.getAvailablePoints() + points);
        baseMapper.updateById(memberPoints);
        
        // 创建积分记录
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setRecordType("EARN");
        record.setBusinessType("ADD");
        record.setPoints(points);
        record.setBalanceBefore(memberPoints.getAvailablePoints() - points);
        record.setBalanceAfter(memberPoints.getAvailablePoints());
        record.setDescription(remark);
        record.setRemark(remark);
        pointsRecordService.create(record);
        
        // 检查是否需要升级
        upgradeMemberLevel(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductPoints(Long userId, Integer points, String remark) {
        MemberPoints memberPoints = getByUserId(userId);
        
        if (memberPoints.getAvailablePoints() < points) {
            throw new BusinessException("积分不足");
        }
        
        // 更新积分
        memberPoints.setAvailablePoints(memberPoints.getAvailablePoints() - points);
        memberPoints.setUsedPoints(memberPoints.getUsedPoints() + points);
        baseMapper.updateById(memberPoints);
        
        // 创建积分记录
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setRecordType("SPEND");
        record.setBusinessType("DEDUCT");
        record.setPoints(-points);
        record.setBalanceBefore(memberPoints.getAvailablePoints() + points);
        record.setBalanceAfter(memberPoints.getAvailablePoints());
        record.setDescription(remark);
        record.setRemark(remark);
        pointsRecordService.create(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void exchange(Long userId, Integer points, String itemName) {
        deductPoints(userId, points, "兑换:" + itemName);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upgradeMemberLevel(Long userId) {
        MemberPoints memberPoints = getByUserId(userId);
        
        // 根据总积分获取应该的等级（支持升级和降级）
        MemberLevel targetLevel = memberLevelService.getLevelByPoints(memberPoints.getTotalPoints());
        
        if (targetLevel != null && !targetLevel.getLevelCode().equals(memberPoints.getLevelCode())) {
            String oldLevel = memberPoints.getLevelCode();
            memberPoints.setLevelCode(targetLevel.getLevelCode());
            baseMapper.updateById(memberPoints);

            // 同步更新 mall_user 表的 memberLevel 字段
            Integer levelNum = levelCodeToNum(targetLevel.getLevelCode());
            mallMemberMapper.update(null, new LambdaUpdateWrapper<MallMember>()
                    .eq(MallMember::getId, userId)
                    .set(MallMember::getMemberLevel, levelNum)
                    .set(MallMember::getLifeCycleStatus, resolveLifecycle(userId)));

            boolean isUpgrade = levelCodeToNum(targetLevel.getLevelCode()) > levelCodeToNum(oldLevel);
            log.info("用户{} {} 等级: {} -> {}", userId,
                    isUpgrade ? "升级" : "降级", oldLevel, targetLevel.getLevelCode());
        }
    }

    /**
     * 定时任务：每天凌晨2点批量检查所有会员的等级升降级
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void scheduledLevelCheck() {
        log.info("开始批量会员等级升降级检查...");
        List<MemberPoints> allPoints = baseMapper.selectList(new LambdaQueryWrapper<>());
        int upgraded = 0, downgraded = 0;
        for (MemberPoints mp : allPoints) {
            try {
                MemberLevel targetLevel = memberLevelService.getLevelByPoints(mp.getTotalPoints());
                if (targetLevel != null && !targetLevel.getLevelCode().equals(mp.getLevelCode())) {
                    boolean isUp = levelCodeToNum(targetLevel.getLevelCode()) > levelCodeToNum(mp.getLevelCode());
                    if (isUp) upgraded++; else downgraded++;
                    mp.setLevelCode(targetLevel.getLevelCode());
                    baseMapper.updateById(mp);
                    Integer levelNum = levelCodeToNum(targetLevel.getLevelCode());
                    mallMemberMapper.update(null, new LambdaUpdateWrapper<MallMember>()
                            .eq(MallMember::getId, mp.getUserId())
                            .set(MallMember::getMemberLevel, levelNum));
                }
            } catch (Exception e) {
                log.warn("用户{}等级检查失败: {}", mp.getUserId(), e.getMessage());
            }
        }
        log.info("批量等级检查完成，升级:{}人，降级:{}人", upgraded, downgraded);
    }

    /**
     * 根据总积分解析生命周期状态
     */
    private String resolveLifecycle(Long userId) {
        MallMember member = mallMemberMapper.selectById(userId);
        if (member == null) return "NORMAL";
        long daysSinceRegister = java.time.Duration.between(member.getCreateTime(), LocalDateTime.now()).toDays();
        long daysSinceLogin = member.getLastLoginTime() != null
                ? java.time.Duration.between(member.getLastLoginTime(), LocalDateTime.now()).toDays() : 9999L;
        if (daysSinceRegister <= 30)                             return "NEW";
        if (daysSinceRegister <= 90 && daysSinceLogin <= 30)    return "GROWING";
        if (daysSinceLogin <= 60)                                return "MATURE";
        if (daysSinceLogin <= 180)                               return "SLEEP";
        return "LOST";
    }

    /**
     * 等级Code转数字（用于比较升降）
     */
    private int levelCodeToNum(String levelCode) {
        if (levelCode == null) return 1;
        switch (levelCode) {
            case "NORMAL":  return 1;
            case "SILVER":  return 2;
            case "GOLD":    return 3;
            case "DIAMOND": return 4;
            default:        return 1;
        }
    }

    @Override
    public Page<MemberPoints> page(Long current, Long size, Long userId, String levelCode) {
        Page<MemberPoints> page = new Page<>(current, size);
        LambdaQueryWrapper<MemberPoints> wrapper = new LambdaQueryWrapper<>();
        
        if (userId != null) {
            wrapper.eq(MemberPoints::getUserId, userId);
        }
        if (levelCode != null) {
            wrapper.eq(MemberPoints::getLevelCode, levelCode);
        }
        
        wrapper.orderByDesc(MemberPoints::getTotalPoints);
        return baseMapper.selectPage(page, wrapper);
    }
}
