package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.inventory.entity.InventoryCheck;
import com.platform.module.inventory.entity.InventoryCheckItem;

import java.util.List;
import java.util.Map;

/**
 * 库存盘点服务接口
 */
public interface InventoryCheckService extends IService<InventoryCheck> {
    
    /**
     * 分页查询盘点单
     */
    Page<InventoryCheck> pageChecks(Page<InventoryCheck> page, InventoryCheck query);
    
    /**
     * 查询盘点单详情（包含明细）
     */
    Map<String, Object> getCheckDetail(Long id);
    
    /**
     * 创建盘点单
     */
    Long createCheck(Map<String, Object> params);
    
    /**
     * 开始盘点
     */
    Boolean startCheck(Long id, Long checkerId, String checkerName);
    
    /**
     * 录入盘点结果
     */
    Boolean recordCheckResult(List<InventoryCheckItem> items);
    
    /**
     * 完成盘点
     */
    Boolean completeCheck(Long id);
    
    /**
     * 审核盘点单
     */
    Boolean approveCheck(Long id, String reviewResult, String reviewRemark, 
                        Long reviewerId, String reviewerName);
    
    /**
     * 调整库存（根据盘点结果）
     */
    Boolean adjustInventory(Long id);
    
    /**
     * 取消盘点
     */
    Boolean cancelCheck(Long id);
    
    /**
     * 查询差异汇总
     */
    Map<String, Object> getDiffSummary(Long id);
}
