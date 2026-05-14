package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.MarketingActivity;
import com.platform.module.mall.mapper.MarketingActivityMapper;
import com.platform.module.mall.service.MarketingActivityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class MarketingActivityServiceImpl extends ServiceImpl<MarketingActivityMapper, MarketingActivity>
        implements MarketingActivityService {

    @Override
    public IPage<MarketingActivity> pageActivities(int pageNum, int pageSize, Map<String, Object> params) {
        LambdaQueryWrapper<MarketingActivity> wrapper = new LambdaQueryWrapper<>();
        if (params != null) {
            if (params.get("activityType") != null) {
                wrapper.eq(MarketingActivity::getActivityType, params.get("activityType"));
            }
            if (params.get("status") != null) {
                wrapper.eq(MarketingActivity::getStatus, params.get("status"));
            }
            if (params.get("keyword") != null) {
                wrapper.like(MarketingActivity::getActivityName, params.get("keyword"));
            }
        }
        wrapper.orderByDesc(MarketingActivity::getPriority)
               .orderByDesc(MarketingActivity::getCreateTime);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public MarketingActivity createActivity(MarketingActivity activity) {
        if (!StringUtils.hasText(activity.getActivityNo())) {
            activity.setActivityNo("ACT" + System.currentTimeMillis());
        }
        if (!StringUtils.hasText(activity.getStatus())) {
            activity.setStatus("DRAFT");
        }
        if (activity.getParticipantCount() == null) {
            activity.setParticipantCount(0);
        }
        save(activity);
        return activity;
    }

    @Override
    public void updateActivity(MarketingActivity activity) {
        if (!updateById(activity)) {
            throw new RuntimeException("活动不存在或已删除");
        }
    }

    @Override
    public void changeStatus(Long id, String status) {
        MarketingActivity activity = getById(id);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        MarketingActivity update = new MarketingActivity();
        update.setId(id);
        update.setStatus(status);
        updateById(update);
        log.info("活动状态变更：activityId={}, status={}", id, status);
    }

    @Override
    public List<MarketingActivity> getActiveByType(String activityType) {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<MarketingActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MarketingActivity::getActivityType, activityType)
               .eq(MarketingActivity::getStatus, "ACTIVE")
               .le(MarketingActivity::getStartTime, now)
               .ge(MarketingActivity::getEndTime, now)
               .orderByDesc(MarketingActivity::getPriority);
        return list(wrapper);
    }
}
