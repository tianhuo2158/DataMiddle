package com.platform.module.event.service;

import com.platform.module.event.dto.InventoryChangeEvent;
import com.platform.module.event.dto.MemberDataEvent;
import com.platform.module.event.dto.OrderStatusEvent;

/**
 * 数据同步服务接口
 * 
 * @author platform
 * @since 2026-01-10
 */
public interface DataSyncService {
    
    /**
     * 同步库存变动
     * 
     * @param event 库存变动事件
     */
    void syncInventoryChange(InventoryChangeEvent event);
    
    /**
     * 同步订单状态
     * 
     * @param event 订单状态事件
     */
    void syncOrderStatus(OrderStatusEvent event);
    
    /**
     * 同步会员数据（给CRM）
     * 
     * @param event 会员数据事件
     */
    void syncMemberData(MemberDataEvent event);
    
    /**
     * 获取实时库存（给小程序/POS查询）
     * 
     * @param productId 商品ID
     * @param warehouseId 仓库ID
     * @return 实时库存数量
     */
    java.math.BigDecimal getRealTimeStock(Long productId, Long warehouseId);
    
    /**
     * 批量获取实时库存
     * 
     * @param productIds 商品ID列表
     * @param warehouseId 仓库ID
     * @return 库存Map <productId, quantity>
     */
    java.util.Map<Long, java.math.BigDecimal> getRealTimeStockBatch(
            java.util.List<Long> productIds, Long warehouseId);
}
