package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.ReplenishSuggestion;
import java.util.List;
import java.util.Map;

/**
 * 补货建议服务接口
 */
public interface ReplenishSuggestionService {
    
    /**
     * 生成补货建议
     * @param params 参数(warehouseId, legalEntityId等)
     * @return 生成的建议数量
     */
    Integer generateSuggestions(Map<String, Object> params);
    
    /**
     * 分页查询补货建议列表
     * @param page 页码
     * @param size 每页大小
     * @param params 查询参数
     * @return 分页结果
     */
    Page<ReplenishSuggestion> getSuggestionPage(Integer page, Integer size, Map<String, Object> params);
    
    /**
     * 获取补货建议详情
     * @param id 建议ID
     * @return 建议详情
     */
    ReplenishSuggestion getSuggestionById(Long id);
    
    /**
     * 采纳补货建议
     * @param id 建议ID
     * @param params 采纳参数(adoptedBy, adoptedName)
     * @return 是否成功
     */
    Boolean adoptSuggestion(Long id, Map<String, Object> params);
    
    /**
     * 忽略补货建议
     * @param id 建议ID
     * @param params 忽略参数(ignoredBy, ignoredName, ignoredReason)
     * @return 是否成功
     */
    Boolean ignoreSuggestion(Long id, Map<String, Object> params);
    
    /**
     * 批量采纳补货建议
     * @param ids 建议ID列表
     * @param params 采纳参数
     * @return 成功数量
     */
    Integer batchAdoptSuggestions(List<Long> ids, Map<String, Object> params);
    
    /**
     * 删除补货建议
     * @param id 建议ID
     * @return 是否成功
     */
    Boolean deleteSuggestion(Long id);
    
    /**
     * 获取补货统计信息
     * @param params 查询参数
     * @return 统计数据
     */
    Map<String, Object> getSuggestionStatistics(Map<String, Object> params);
}
