package com.platform.module.presale.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.presale.entity.PresaleActivity;

import java.util.List;

public interface PresaleActivityService {

    /** 创建预售活动 */
    PresaleActivity createActivity(PresaleActivity activity);

    /** 更新活动 */
    void updateActivity(PresaleActivity activity);

    /** 激活活动（DRAFT → ACTIVE，同时初始化Redis配额） */
    void activateActivity(Long activityId);

    /** 关闭活动 */
    void closeActivity(Long activityId, String reason);

    /** 推进状态（定金截止 → 尾款期） */
    void advanceToBalancePhase(Long activityId);

    /** 分页查询 */
    IPage<PresaleActivity> page(Page<PresaleActivity> page, String status, String festivalTag, String keyword);

    /** 查询详情 */
    PresaleActivity getDetail(Long activityId);

    /** 按节日标签查询活动列表 */
    List<PresaleActivity> listByFestivalTag(String festivalTag);

    /** 获取活动实时统计（已售/剩余配额/销售金额） */
    java.util.Map<String, Object> getActivityStats(Long activityId);
}
