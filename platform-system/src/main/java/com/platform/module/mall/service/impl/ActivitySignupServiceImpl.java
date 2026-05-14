package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.ActivitySignup;
import com.platform.module.mall.entity.MarketingActivity;
import com.platform.module.mall.mapper.ActivitySignupMapper;
import com.platform.module.mall.service.ActivitySignupService;
import com.platform.module.mall.service.MarketingActivityService;
import com.platform.module.mall.service.MemberPointsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 活动报名 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ActivitySignupServiceImpl extends ServiceImpl<ActivitySignupMapper, ActivitySignup>
        implements ActivitySignupService {

    private final MarketingActivityService marketingActivityService;
    private final MemberPointsService memberPointsService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivitySignup signupWithPoints(Long userId, Long activityId, int points) {
        MarketingActivity activity = getAndValidateActivity(activityId);

        // 检查是否已报名
        if (hasSignup(userId, activityId)) {
            throw new RuntimeException("您已报名该活动，请勿重复报名");
        }

        // 扣减积分
        String remark = "活动报名: " + activity.getActivityName();
        memberPointsService.deductPoints(userId, points, remark);

        // 创建报名记录
        ActivitySignup signup = new ActivitySignup();
        signup.setActivityId(activityId);
        signup.setActivityName(activity.getActivityName());
        signup.setUserId(userId);
        signup.setSignupStatus("REGISTERED");
        signup.setPayType("POINTS");
        signup.setSignupPoints(points);
        signup.setSignupFee(BigDecimal.ZERO);
        signup.setCheckinCode(generateCheckinCode(activityId, userId));
        this.save(signup);

        log.info("[ActivitySignup] userId={} signed up activityId={} with points={}", userId, activityId, points);
        return signup;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> signupWithFee(Long userId, Long activityId, BigDecimal fee) {
        MarketingActivity activity = getAndValidateActivity(activityId);

        // 检查是否已报名
        if (hasSignup(userId, activityId)) {
            throw new RuntimeException("您已报名该活动，请勿重复报名");
        }

        // 生成报名订单号
        String orderNo = "SU" + System.currentTimeMillis() + String.format("%03d", userId % 1000);

        // 创建报名记录（等待付款）
        ActivitySignup signup = new ActivitySignup();
        signup.setActivityId(activityId);
        signup.setActivityName(activity.getActivityName());
        signup.setUserId(userId);
        signup.setSignupStatus("REGISTERED");  // 免费/预报名状态，付款后更新为PAID
        signup.setPayType("FEE");
        signup.setSignupPoints(0);
        signup.setSignupFee(fee != null ? fee : BigDecimal.ZERO);
        signup.setOrderNo(orderNo);
        signup.setCheckinCode(generateCheckinCode(activityId, userId));
        this.save(signup);

        Map<String, Object> result = new HashMap<>();
        result.put("signupId", signup.getId());
        result.put("orderNo", orderNo);
        result.put("activityName", activity.getActivityName());
        result.put("fee", fee);
        log.info("[ActivitySignup] userId={} created fee signup for activityId={}, orderNo={}", userId, activityId, orderNo);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkin(Long signupId, Long userId, String code) {
        ActivitySignup signup = this.getById(signupId);
        if (signup == null) throw new RuntimeException("报名记录不存在");
        if (!signup.getUserId().equals(userId)) throw new RuntimeException("无权限操作");
        if ("CHECKED_IN".equals(signup.getSignupStatus())) throw new RuntimeException("已经签到过了");
        if ("CANCELLED".equals(signup.getSignupStatus()) || "REFUNDED".equals(signup.getSignupStatus())) {
            throw new RuntimeException("该报名已取消/退款，无法签到");
        }
        // 验证签到码
        if (code != null && !code.isBlank() && signup.getCheckinCode() != null) {
            if (!signup.getCheckinCode().equalsIgnoreCase(code.trim())) {
                throw new RuntimeException("签到码不正确");
            }
        }
        signup.setSignupStatus("CHECKED_IN");
        signup.setCheckinTime(LocalDateTime.now());
        this.updateById(signup);
        log.info("[ActivitySignup] userId={} checked in signupId={}", userId, signupId);
    }

    @Override
    public List<Map<String, Object>> mySignups(Long userId) {
        LambdaQueryWrapper<ActivitySignup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivitySignup::getUserId, userId)
               .orderByDesc(ActivitySignup::getCreateTime);
        List<ActivitySignup> signups = this.list(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (ActivitySignup s : signups) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", s.getId());
            item.put("activityId", s.getActivityId());
            item.put("activityName", s.getActivityName());
            item.put("activityType", "SIGNUP");
            item.put("signupStatus", s.getSignupStatus());
            item.put("payType", s.getPayType());
            item.put("signupPoints", s.getSignupPoints());
            item.put("signupFee", s.getSignupFee());
            item.put("orderNo", s.getOrderNo());
            item.put("checkinTime", s.getCheckinTime() != null ? s.getCheckinTime().format(fmt) : "");
            item.put("createTime", s.getCreateTime() != null ? s.getCreateTime().format(fmt) : "");
            item.put("canCheckin", "REGISTERED".equals(s.getSignupStatus()) || "PAID".equals(s.getSignupStatus()));
            // 补充活动详情
            try {
                MarketingActivity activity = marketingActivityService.getById(s.getActivityId());
                if (activity != null) {
                    String activityTime = "";
                    if (activity.getStartTime() != null) {
                        activityTime = activity.getStartTime().format(fmt);
                        if (activity.getEndTime() != null) {
                            activityTime += " ~ " + activity.getEndTime().format(fmt);
                        }
                    }
                    item.put("activityTime", activityTime);
                    item.put("location", activity.getRemark()); // remark复用为地点
                    item.put("description", activity.getDescription());
                }
            } catch (Exception e) {
                log.warn("[MySignups] Failed to load activity detail for activityId={}", s.getActivityId());
            }
            result.add(item);
        }
        return result;
    }

    @Override
    public boolean hasSignup(Long userId, Long activityId) {
        LambdaQueryWrapper<ActivitySignup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivitySignup::getUserId, userId)
               .eq(ActivitySignup::getActivityId, activityId)
               .notIn(ActivitySignup::getSignupStatus, "CANCELLED", "REFUNDED");
        Long count = this.count(wrapper);
        return count != null && count > 0;
    }

    // ==================== 内部工具方法 ====================

    private MarketingActivity getAndValidateActivity(Long activityId) {
        MarketingActivity activity = marketingActivityService.getById(activityId);
        if (activity == null) throw new RuntimeException("活动不存在");
        if (!"ACTIVE".equals(activity.getStatus())) throw new RuntimeException("活动未进行中");
        LocalDateTime now = LocalDateTime.now();
        if (activity.getStartTime() != null && now.isBefore(activity.getStartTime())) {
            throw new RuntimeException("活动尚未开始");
        }
        if (activity.getEndTime() != null && now.isAfter(activity.getEndTime())) {
            throw new RuntimeException("活动已结束");
        }
        return activity;
    }

    /**
     * 生成6位签到码（活动ID+用户ID哈希）
     */
    private String generateCheckinCode(Long activityId, Long userId) {
        int hash = (activityId.intValue() * 31 + userId.intValue()) & 0x7FFFFFFF;
        return String.format("%06d", hash % 1000000);
    }
}
