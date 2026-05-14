package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.InventoryTurnoverAnalysis;

import java.util.List;
import java.util.Map;

/**
 * 库存周转率分析服务接口
 *
 * @author platform
 * @since 2026-02-11
 */
public interface InventoryTurnoverAnalysisService {

    /**
     * 计算库存周转率
     *
     * @param period 分析周期（DAILY/WEEKLY/MONTHLY/QUARTERLY/YEARLY）
     * @return 分析结果列表
     */
    List<InventoryTurnoverAnalysis> calculateTurnoverRate(String period);

    /**
     * 根据商品查询周转率分析
     *
     * @param productId 商品ID
     * @return 分析结果
     */
    InventoryTurnoverAnalysis getByProduct(Long productId);

    /**
     * 根据评级查询
     *
     * @param rating 评级（EXCELLENT/GOOD/AVERAGE/POOR）
     * @return 分析结果列表
     */
    List<InventoryTurnoverAnalysis> getByRating(String rating);

    /**
     * 分页查询周转率分析
     *
     * @param page   页码
     * @param size   每页大小
     * @param params 查询参数
     * @return 分页结果
     */
    Page<InventoryTurnoverAnalysis> getPage(Integer page, Integer size, Map<String, Object> params);

    /**
     * 根据ID查询详情
     *
     * @param id 主键
     * @return 分析结果
     */
    InventoryTurnoverAnalysis getById(Long id);

    /**
     * 删除分析记录
     *
     * @param id 主键
     */
    void deleteById(Long id);
}
