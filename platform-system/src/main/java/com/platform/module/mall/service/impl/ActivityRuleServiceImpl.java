package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.ActivityRule;
import com.platform.module.mall.mapper.ActivityRuleMapper;
import com.platform.module.mall.service.ActivityRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ActivityRuleServiceImpl extends ServiceImpl<ActivityRuleMapper, ActivityRule>
        implements ActivityRuleService {

    @Override
    public List<ActivityRule> getByActivityId(Long activityId) {
        LambdaQueryWrapper<ActivityRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityRule::getActivityId, activityId)
               .orderByAsc(ActivityRule::getSortOrder);
        return list(wrapper);
    }

    @Override
    @Transactional
    public void saveRules(Long activityId, List<ActivityRule> rules) {
        // 先删除旧规则
        LambdaQueryWrapper<ActivityRule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityRule::getActivityId, activityId);
        remove(wrapper);
        // 插入新规则
        rules.forEach(r -> {
            r.setActivityId(activityId);
            if (r.getSortOrder() == null) r.setSortOrder(0);
        });
        if (!rules.isEmpty()) {
            saveBatch(rules);
        }
    }

    @Override
    public BigDecimal calculateDiscount(Long activityId, BigDecimal orderAmount, int quantity) {
        List<ActivityRule> rules = getByActivityId(activityId);
        if (rules.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalDiscount = BigDecimal.ZERO;

        // 按满足条件降序排列，找最优惠的规则
        List<ActivityRule> matched = rules.stream()
            .filter(r -> {
                if ("AMOUNT".equals(r.getConditionType())) {
                    return orderAmount.compareTo(r.getConditionValue()) >= 0;
                } else if ("QUANTITY".equals(r.getConditionType())) {
                    return BigDecimal.valueOf(quantity).compareTo(r.getConditionValue()) >= 0;
                }
                return false;
            })
            .sorted(Comparator.comparing(ActivityRule::getConditionValue).reversed())
            .collect(Collectors.toList());

        if (matched.isEmpty()) {
            return BigDecimal.ZERO;
        }

        for (ActivityRule rule : matched) {
            if ("FULL_REDUCE".equals(rule.getRuleType())) {
                totalDiscount = totalDiscount.add(rule.getDiscountValue());
            } else if ("FULL_DISCOUNT".equals(rule.getRuleType())) {
                // 折扣率如0.8，折扣金额 = 原价 * (1 - 折扣率)
                BigDecimal discountAmount = orderAmount.multiply(
                    BigDecimal.ONE.subtract(rule.getDiscountValue()));
                totalDiscount = totalDiscount.add(discountAmount);
            }
            // 不叠加时只取第一个最大优惠
            if (rule.getStackable() == null || rule.getStackable() == 0) {
                break;
            }
        }

        return totalDiscount;
    }
}
