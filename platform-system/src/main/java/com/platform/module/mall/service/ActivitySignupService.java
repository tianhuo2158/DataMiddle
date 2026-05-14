package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.ActivitySignup;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 活动报名 Service 接口
 */
public interface ActivitySignupService extends IService<ActivitySignup> {

    /**
     * 积分报名
     * @param userId     用户ID
     * @param activityId 活动ID
     * @param points     消耗积分
     * @return 报名记录
     */
    ActivitySignup signupWithPoints(Long userId, Long activityId, int points);

    /**
     * 付费报名（创建订单）
     * @param userId     用户ID
     * @param activityId 活动ID
     * @param fee        报名费
     * @return 包含 orderNo 的报名信息
     */
    Map<String, Object> signupWithFee(Long userId, Long activityId, BigDecimal fee);

    /**
     * 签到（输入签到码或扫码）
     * @param signupId   报名记录ID
     * @param userId     用户ID
     * @param code       签到码
     */
    void checkin(Long signupId, Long userId, String code);

    /**
     * 查询用户的报名列表（带活动信息）
     */
    List<Map<String, Object>> mySignups(Long userId);

    /**
     * 查询用户是否已报名某活动
     */
    boolean hasSignup(Long userId, Long activityId);
}
