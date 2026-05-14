package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.ActivityRule;

import java.math.BigDecimal;
import java.util.List;

public interface ActivityRuleService extends IService<ActivityRule> {

    /** 查询活动规则列表 */
    List<ActivityRule> getByActivityId(Long activityId);

    /** 批量保存规则（先删后插） */
    void saveRules(Long activityId, List<ActivityRule> rules);

    /** 计算优惠金额（根据规则类型和购买金额） */
    BigDecimal calculateDiscount(Long activityId, BigDecimal orderAmount, int quantity);
}
