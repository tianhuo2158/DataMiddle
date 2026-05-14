package com.platform.module.inventory.service;

import com.platform.module.inventory.entity.ReplenishmentSuggestion;

import java.util.List;

/**
 * 补货建议Service
 *
 * @author platform
 * @since 2026-02-12
 */
public interface ReplenishmentSuggestionService {

    /**
     * 生成补货建议
     */
    void generateSuggestions();

    /**
     * 根据优先级查询补货建议
     */
    List<ReplenishmentSuggestion> getByPriority(String priority);

    /**
     * 根据商品ID查询补货建议
     */
    ReplenishmentSuggestion getByProductId(Long productId);

    /**
     * 审核补货建议
     */
    void approveSuggestion(Long id, Long userId);

    /**
     * 获取补货统计信息
     */
    Object getStatistics();
}
