package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.inventory.entity.InventoryTransfer;
import java.util.List;
import java.util.Map;

/**
 * 库存调拨Service接口
 */
public interface InventoryTransferService extends IService<InventoryTransfer> {
    
    /**
     * 创建调拨单
     * @param params 调拨单参数
     * @return 调拨单ID
     */
    Long createTransfer(Map<String, Object> params);
    
    /**
     * 分页查询调拨单
     * @param params 查询参数
     * @return 分页结果
     */
    Page<InventoryTransfer> pageTransfers(Map<String, Object> params);
    
    /**
     * 获取调拨单详情（包含明细）
     * @param id 调拨单ID
     * @return 调拨单详情
     */
    Map<String, Object> getTransferDetail(Long id);
    
    /**
     * 审核调拨单
     * @param id 调拨单ID
     * @param params 审核参数
     * @return 审核结果
     */
    Boolean approveTransfer(Long id, Map<String, Object> params);
    
    /**
     * 执行调出（减少调出仓库库存）
     * @param id 调拨单ID
     * @return 操作结果
     */
    Boolean executeOut(Long id);
    
    /**
     * 更新物流信息
     * @param id 调拨单ID
     * @param params 物流参数
     * @return 操作结果
     */
    Boolean updateLogistics(Long id, Map<String, Object> params);
    
    /**
     * 确认到达
     * @param id 调拨单ID
     * @return 操作结果
     */
    Boolean confirmArrival(Long id);
    
    /**
     * 执行入库（增加调入仓库库存）
     * @param id 调拨单ID
     * @param items 入库明细（可包含实收数量）
     * @return 操作结果
     */
    Boolean executeIn(Long id, List<Map<String, Object>> items);
    
    /**
     * 取消调拨单
     * @param id 调拨单ID
     * @return 操作结果
     */
    Boolean cancelTransfer(Long id);
    
    /**
     * 查询在途库存
     * @param warehouseId 仓库ID
     * @return 在途库存列表
     */
    List<Map<String, Object>> getInTransitInventory(Long warehouseId);
}
