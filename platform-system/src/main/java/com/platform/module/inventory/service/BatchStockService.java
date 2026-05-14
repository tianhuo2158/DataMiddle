package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.dto.BatchStockQueryDTO;
import com.platform.module.inventory.vo.BatchStockVO;

import java.util.List;

/**
 * 批次库存服务接口
 *
 * @author platform
 * @since 2026-01-09
 */
public interface BatchStockService {

    /**
     * 分页查询批次库存
     *
     * @param page  分页对象
     * @param query 查询条件
     * @return 批次库存分页列表
     */
    IPage<BatchStockVO> pageList(Page<BatchStockVO> page, BatchStockQueryDTO query);

    /**
     * 查询批次库存详情
     *
     * @param batchNo 批次号
     * @return 批次库存详情
     */
    BatchStockVO getByBatchNo(String batchNo);

    /**
     * 查询商品的所有批次库存(FIFO排序)
     *
     * @param productId     商品ID
     * @param warehouseId   仓库ID
     * @param legalEntityId 法人主体ID
     * @return 批次库存列表
     */
    List<BatchStockVO> listByProduct(Long productId, Long warehouseId, Long legalEntityId);

    /**
     * 查询即将过期批次
     *
     * @param warehouseId   仓库ID (可选)
     * @param legalEntityId 法人主体ID (可选)
     * @param days          天数 (默认7天)
     * @return 即将过期批次列表
     */
    List<BatchStockVO> getExpiringBatches(Long warehouseId, Long legalEntityId, Integer days);

    /**
     * 查询已过期批次
     *
     * @param warehouseId   仓库ID (可选)
     * @param legalEntityId 法人主体ID (可选)
     * @return 已过期批次列表
     */
    List<BatchStockVO> getExpiredBatches(Long warehouseId, Long legalEntityId);

    /**
     * 查询库龄超标批次
     *
     * @param warehouseId   仓库ID (可选)
     * @param legalEntityId 法人主体ID (可选)
     * @param days          库龄天数阈值
     * @return 库龄超标批次列表
     */
    List<BatchStockVO> getAgingBatches(Long warehouseId, Long legalEntityId, Integer days);

    /**
     * 计算批次库存总览
     *
     * @param query 查询条件
     * @return 批次库存统计
     */
    BatchStockSummary getSummary(BatchStockQueryDTO query);

    /**
     * 批次库存统计
     */
    class BatchStockSummary {
        private Integer totalBatches;        // 总批次数
        private Integer availableBatches;    // 可用批次数
        private Integer expiringBatches;     // 即将过期批次数
        private Integer expiredBatches;      // 已过期批次数
        private java.math.BigDecimal totalQuantity;      // 总数量
        private java.math.BigDecimal availableQuantity;  // 可用数量
        private java.math.BigDecimal totalAmount;        // 总金额

        public Integer getTotalBatches() {
            return totalBatches;
        }

        public void setTotalBatches(Integer totalBatches) {
            this.totalBatches = totalBatches;
        }

        public Integer getAvailableBatches() {
            return availableBatches;
        }

        public void setAvailableBatches(Integer availableBatches) {
            this.availableBatches = availableBatches;
        }

        public Integer getExpiringBatches() {
            return expiringBatches;
        }

        public void setExpiringBatches(Integer expiringBatches) {
            this.expiringBatches = expiringBatches;
        }

        public Integer getExpiredBatches() {
            return expiredBatches;
        }

        public void setExpiredBatches(Integer expiredBatches) {
            this.expiredBatches = expiredBatches;
        }

        public java.math.BigDecimal getTotalQuantity() {
            return totalQuantity;
        }

        public void setTotalQuantity(java.math.BigDecimal totalQuantity) {
            this.totalQuantity = totalQuantity;
        }

        public java.math.BigDecimal getAvailableQuantity() {
            return availableQuantity;
        }

        public void setAvailableQuantity(java.math.BigDecimal availableQuantity) {
            this.availableQuantity = availableQuantity;
        }

        public java.math.BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public void setTotalAmount(java.math.BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
        }
    }
}
