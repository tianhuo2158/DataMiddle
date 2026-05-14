package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.InventoryOptimizationSuggestion;

import java.util.Map;

/**
 * 库存优化建议Service接口
 *
 * @author platform
 * @since 2026-02-13
 */
public interface InventoryOptimizationSuggestionService {

    /**
     * 生成优化建议
     */
    InventoryOptimizationSuggestion generateSuggestion(Map<String, Object> params);

    /**
     * 分页查询建议
     */
    Page<InventoryOptimizationSuggestion> getSuggestionList(Integer pageNum, Integer pageSize);

    /**
     * 查询详情
     */
    InventoryOptimizationSuggestion getById(Long id);

    /**
     * 按类型查询
     */
    Page<InventoryOptimizationSuggestion> getByType(String type, Integer pageNum, Integer pageSize);

    /**
     * 按仓库查询
     */
    Page<InventoryOptimizationSuggestion> getByWarehouse(Long warehouseId, Integer pageNum, Integer pageSize);

    /**
     * 实施建议
     */
    void implementSuggestion(Long id, Map<String, Object> params);

    /**
     * 删除建议
     */
    void deleteById(Long id);
}
