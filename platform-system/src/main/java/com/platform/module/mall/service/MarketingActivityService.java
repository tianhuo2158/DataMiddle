package com.platform.module.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.MarketingActivity;

import java.util.Map;

public interface MarketingActivityService extends IService<MarketingActivity> {

    /** 分页查询活动列表 */
    IPage<MarketingActivity> pageActivities(int pageNum, int pageSize, Map<String, Object> params);

    /** 创建活动 */
    MarketingActivity createActivity(MarketingActivity activity);

    /** 更新活动 */
    void updateActivity(MarketingActivity activity);

    /** 上线/下线活动 */
    void changeStatus(Long id, String status);

    /** 根据类型查询进行中的活动 */
    java.util.List<MarketingActivity> getActiveByType(String activityType);
}
