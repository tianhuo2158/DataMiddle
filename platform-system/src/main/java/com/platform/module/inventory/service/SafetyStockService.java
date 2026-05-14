package com.platform.module.inventory.service;

import com.platform.module.inventory.dto.ReplenishSuggestionDTO;
import com.platform.module.inventory.dto.SafetyStockAlertDTO;
import java.util.List;

/**
 * 安全库存服务
 */
public interface SafetyStockService {
    
    /**
     * 获取安全库存预警列表
     */
    List<SafetyStockAlertDTO> getAlertList(Long warehouseId, Integer alertLevel);
    
    /**
     * 获取补货建议
     */
    List<ReplenishSuggestionDTO> getReplenishSuggestions(Long warehouseId, Integer priority);
    
    /**
     * 自动检查安全库存并发送预警
     */
    void checkAndAlert();
    
    /**
     * 计算建议补货量
     */
    ReplenishSuggestionDTO calculateReplenishQty(Long productId, Long warehouseId, Long legalEntityId);
}
