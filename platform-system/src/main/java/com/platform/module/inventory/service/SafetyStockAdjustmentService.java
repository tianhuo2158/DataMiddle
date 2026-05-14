package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.SafetyStockAdjustmentLog;

import java.util.List;
import java.util.Map;

/**
 * 安全库存动态调整服务接口
 *
 * @author platform
 * @since 2026-02-11
 */
public interface SafetyStockAdjustmentService {

    /**
     * 自动调整安全库存
     *
     * @return 调整记录列表
     */
    List<SafetyStockAdjustmentLog> autoAdjustSafetyStock();

    /**
     * 手动调整安全库存
     *
     * @param productId        商品ID
     * @param warehouseId      仓库ID
     * @param newSafetyStock   新安全库存
     * @param adjustmentReason 调整原因
     * @return 是否成功
     */
    boolean manualAdjustSafetyStock(Long productId, Long warehouseId, Integer newSafetyStock, String adjustmentReason);

    /**
     * 根据商品查询调整历史
     *
     * @param productId 商品ID
     * @return 调整记录列表
     */
    List<SafetyStockAdjustmentLog> getLogByProduct(Long productId);

    /**
     * 分页查询调整历史
     *
     * @param page   页码
     * @param size   每页大小
     * @param params 查询参数
     * @return 分页结果
     */
    Page<SafetyStockAdjustmentLog> getPage(Integer page, Integer size, Map<String, Object> params);

    /**
     * 根据ID查询详情
     *
     * @param id 主键
     * @return 调整记录
     */
    SafetyStockAdjustmentLog getById(Long id);
}
