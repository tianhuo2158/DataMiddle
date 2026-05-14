package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.mall.entity.MallMember;
import com.platform.module.mall.entity.MallMemberSign;
import com.platform.module.mall.mapper.MallMemberMapper;
import com.platform.module.mall.mapper.MallMemberSignMapper;
import com.platform.module.mall.service.IMallMemberPointsLogService;
import com.platform.module.mall.service.IMallMemberSignService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Member Sign Service Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallMemberSignServiceImpl implements IMallMemberSignService {

    private final MallMemberSignMapper signMapper;
    private final MallMemberMapper memberMapper;
    private final IMallMemberPointsLogService pointsLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> signIn(Long memberId) {
        Map<String, Object> result = new HashMap<>();
        
        // Check if already signed today
        if (hasSignedToday(memberId)) {
            result.put("success", false);
            result.put("message", "Already signed in today");
            return result;
        }

        // Get member info
        MallMember member = memberMapper.selectById(memberId);
        if (member == null) {
            result.put("success", false);
            result.put("message", "Member not found");
            return result;
        }

        // Calculate continuous days
        int continuousDays = getContinuousDays(memberId) + 1;
        
        // Calculate points reward (base: 10, +5 for every 7 days)
        int basePoints = 10;
        int bonusPoints = (continuousDays / 7) * 5;
        int totalPoints = basePoints + bonusPoints;

        // Create sign record
        MallMemberSign sign = new MallMemberSign();
        sign.setGroupCode("JT001");
        sign.setMemberId(memberId);
        sign.setMemberName(member.getNickname());
        sign.setSignDate(LocalDate.now());
        sign.setContinuousDays(continuousDays);
        sign.setPointsReward(totalPoints);
        
        signMapper.insert(sign);

        // Add points
        pointsLogService.addPoints(memberId, null, totalPoints, "Daily sign-in reward");

        result.put("success", true);
        result.put("message", "Sign-in successful");
        result.put("continuousDays", continuousDays);
        result.put("pointsReward", totalPoints);
        
        return result;
    }

    @Override
    public boolean hasSignedToday(Long memberId) {
        LambdaQueryWrapper<MallMemberSign> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberSign::getMemberId, memberId)
               .eq(MallMemberSign::getSignDate, LocalDate.now());
        return signMapper.selectCount(wrapper) > 0;
    }

    @Override
    public int getContinuousDays(Long memberId) {
        // Get latest sign record
        LambdaQueryWrapper<MallMemberSign> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberSign::getMemberId, memberId)
               .orderByDesc(MallMemberSign::getSignDate)
               .last("LIMIT 1");
        
        MallMemberSign lastSign = signMapper.selectOne(wrapper);
        
        if (lastSign == null) {
            return 0;
        }

        // Check if signed yesterday
        LocalDate yesterday = LocalDate.now().minusDays(1);
        if (lastSign.getSignDate().equals(yesterday)) {
            return lastSign.getContinuousDays();
        } else if (lastSign.getSignDate().equals(LocalDate.now())) {
            return lastSign.getContinuousDays();
        } else {
            // Break continuous
            return 0;
        }
    }

    @Override
    public List<MallMemberSign> getSignRecords(Long memberId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<MallMemberSign> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberSign::getMemberId, memberId);
        
        if (startDate != null) {
            wrapper.ge(MallMemberSign::getSignDate, startDate);
        }
        
        if (endDate != null) {
            wrapper.le(MallMemberSign::getSignDate, endDate);
        }
        
        wrapper.orderByAsc(MallMemberSign::getSignDate);
        return signMapper.selectList(wrapper);
    }

    @Override
    public int getMonthSignDays(Long memberId, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.atEndOfMonth();
        
        LambdaQueryWrapper<MallMemberSign> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberSign::getMemberId, memberId)
               .ge(MallMemberSign::getSignDate, startDate)
               .le(MallMemberSign::getSignDate, endDate);
        
        Long count = signMapper.selectCount(wrapper);
        return count != null ? count.intValue() : 0;
    }
}
