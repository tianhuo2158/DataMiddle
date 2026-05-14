package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.MemberBehaviorLog;

import java.util.List;
import java.util.Map;

/**
 * 会员行为埋点 Service
 */
public interface IMemberBehaviorLogService {

    /**
     * 单条上报（小程序实时上报关键行为）
     */
    void report(MemberBehaviorLog log);

    /**
     * 批量上报（小程序离线缓存后批量提交，最多100条）
     */
    void batchReport(List<MemberBehaviorLog> logs);

    /**
     * 分页查询会员行为记录（后台管理用）
     */
    Page<MemberBehaviorLog> page(Long memberId, String behaviorType, int pageNum, int pageSize);

    /**
     * 查询会员近 N 天行为摘要（用于 RFM 实时计算）
     * 返回：{behaviorType, cnt, totalAmount}
     */
    List<Map<String, Object>> summary(Long memberId, int days);

    /**
     * 查询会员品类偏好（用于个性化推荐）
     * 返回：{productCategory, cnt} 按 cnt 降序
     */
    List<Map<String, Object>> categoryPreference(Long memberId, int days);

    /**
     * 热门商品（最近 N 天浏览/加购次数 TOP K）
     */
    List<Map<String, Object>> hotProducts(int days, int topK);
}
