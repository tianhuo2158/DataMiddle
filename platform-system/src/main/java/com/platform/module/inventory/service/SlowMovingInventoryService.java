package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.SlowMovingInventory;

import java.util.Map;

/**
 * 滞销商品Service接口
 *
 * @author platform
 * @since 2026-02-13
 */
public interface SlowMovingInventoryService {

    /**
     * 检测滞销商品
     */
    SlowMovingInventory detectSlowMoving(Map<String, Object> params);

    /**
     * 分页查询滞销商品
     */
    Page<SlowMovingInventory> getSlowMovingList(Integer pageNum, Integer pageSize);

    /**
     * 查询详情
     */
    SlowMovingInventory getById(Long id);

    /**
     * 按仓库查询
     */
    Page<SlowMovingInventory> getByWarehouse(Long warehouseId, Integer pageNum, Integer pageSize);

    /**
     * 按风险等级查询
     */
    Page<SlowMovingInventory> getByRiskLevel(String riskLevel, Integer pageNum, Integer pageSize);

    /**
     * 处理滞销商品
     */
    void handleSlowMoving(Long id, Map<String, Object> params);

    /**
     * 删除记录
     */
    void deleteById(Long id);
}
