package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.MemberSegment;

import java.util.List;
import java.util.Map;

/**
 * 会员分群引擎 Service
 */
public interface IMemberSegmentService {

    /**
     * 创建分群
     */
    void create(MemberSegment segment);

    /**
     * 更新分群配置
     */
    void update(MemberSegment segment);

    /**
     * 删除分群
     */
    void delete(Long id);

    /**
     * 分页查询分群列表
     */
    Page<MemberSegment> page(int current, int size, String segmentName);

    /**
     * 执行分群规则，刷新分群结果（计算哪些会员在该分群中）
     */
    int refreshSegment(Long segmentId);

    /**
     * 每日自动刷新所有 refreshMode=DAILY 的分群
     */
    void dailyRefreshAll();

    /**
     * 预估分群人数（不持久化，实时计算）
     */
    int estimateCount(String rulesJson);

    /**
     * 查询分群内会员ID列表
     */
    List<Long> getMemberIds(Long segmentId);

    /**
     * 定向发券：给分群内所有会员发放指定优惠券
     * @return 成功发券人数
     */
    int sendCouponToSegment(Long segmentId, Long couponTemplateId, String operator);

    /**
     * 分群效果统计
     */
    Map<String, Object> getSegmentStats(Long segmentId);
}
