package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.dto.StockAdjustDTO;
import com.platform.module.inventory.dto.StockQueryDTO;
import com.platform.module.inventory.vo.StockAdjustmentVO;
import com.platform.module.inventory.vo.StockStatisticsVO;
import com.platform.module.inventory.vo.StockVO;

import java.util.List;

/**
 * 库存服务接口
 *
 * @author platform
 * @since 2026-01-03
 */
public interface InventoryService {

    /**
     * 采购入库
     * 根据采购订单更新库存
     *
     * @param orderId 采购订单ID
     */
    void purchaseReceipt(Long orderId);

    /**
     * 销售出库
     * 根据销售订单减少库存
     *
     * @param orderId 销售订单ID
     */
    void salesDelivery(Long orderId);

    /**
     * 查询库存
     *
     * @param warehouseId 仓库ID
     * @param productId 商品ID
     * @param legalEntityId 法人主体ID
     * @return 可用库存数量
     */
    Integer queryStock(Long warehouseId, Long productId, Long legalEntityId);

    /**
     * 根据商品编码查询可用库存（所有仓库总和）
     *
     * @param productCode 商品编码
     * @return 可用库存总数量
     */
    Integer getAvailableStock(String productCode);

    /**
     * 分页查询库存列表
     *
     * @param page 分页对象
     * @param query 查询条件
     * @return 库存列表
     */
    IPage<StockVO> pageList(Page<StockVO> page, StockQueryDTO query);

    /**
     * 查询库存统计
     *
     * @param query 查询条件
     * @return 统计信息
     */
    StockStatisticsVO getStatistics(StockQueryDTO query);

    /**
     * 查询预警库存列表
     *
     * @param query 查询条件
     * @return 预警库存列表
     */
    List<StockVO> getAlertStocks(StockQueryDTO query);

    /**
     * 库存调整
     *
     * @param dto 调整请求
     * @return 调整后的库存数量
     */
    Integer adjustStock(StockAdjustDTO dto);

    /**
     * 分页查询库存调整记录
     *
     * @param page 分页对象
     * @param warehouseId 仓库ID（可选）
     * @param productId 商品ID（可选）
     * @param adjustmentType 调整类型（可选）
     * @param reasonCode 调整原因（可选）
     * @return 调整记录列表
     */
    IPage<StockAdjustmentVO> pageAdjustmentRecords(Page<StockAdjustmentVO> page, 
                                                     Long warehouseId, 
                                                     Long productId, 
                                                     String adjustmentType, 
                                                     Integer reasonCode);

    /**
     * 扣减库存（通用方法）
     *
     * @param warehouseId 仓库ID
     * @param productId 商品ID
     * @param quantity 扣减数量
     * @param legalEntityId 法人主体ID
     * @param remark 备注说明
     */
    void decreaseStock(Long warehouseId, Long productId, Integer quantity, Long legalEntityId, String remark);
}
