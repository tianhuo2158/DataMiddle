package com.platform.module.mall.service;

import com.platform.module.mall.entity.MemberTag;
import com.platform.module.mall.entity.MemberTagRelation;

import java.util.List;
import java.util.Map;

/**
 * 会员标签 Service
 */
public interface IMemberTagService {

    // ===== 标签定义管理 =====

    List<MemberTag> getAllTags();

    List<MemberTag> getTagsByLevel(String level);

    void createTag(MemberTag tag);

    void updateTag(MemberTag tag);

    void deleteTag(Long id);

    // ===== 会员打标 =====

    /**
     * 给会员打标签（自动或手动）
     */
    void addTag(Long memberId, String tagCode, String tagValue, String source, String operator);

    /**
     * 移除会员标签
     */
    void removeTag(Long memberId, String tagCode);

    /**
     * 查询会员所有标签
     */
    List<MemberTagRelation> getMemberTags(Long memberId);

    /**
     * 查询某标签下的会员数
     */
    Long countByTag(String tagCode);

    /**
     * 查询某标签下的会员ID列表
     */
    List<Long> getMemberIdsByTag(String tagCode);

    // ===== 自动打标任务 =====

    /**
     * 每日凌晨3点：自动打标（消费能力/RFM/生命周期）
     */
    void autoTagging();

    /**
     * 批量更新消费能力标签（HIGH/MID/LOW）
     */
    void batchUpdateConsumptionTag(List<Long> memberIds);

    /**
     * 批量更新RFM分层（VIP/GROWTH/NORMAL/SLEEP/LOST）
     */
    void batchUpdateRfmTag(List<Long> memberIds);

    /**
     * 批量更新生命周期标签（NEW/GROWING/MATURE/SLEEP/LOST）
     */
    void batchUpdateLifecycleTag(List<Long> memberIds);

    /**
     * 每周日：更新节日偏好标签
     */
    void batchUpdateFestivalPreferenceTag();

    /**
     * 标签使用统计（返回各标签及其会员数）
     */
    List<Map<String, Object>> getTagStatistics();
}
