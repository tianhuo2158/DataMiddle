package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.dto.BatchStockQueryDTO;
import com.platform.module.inventory.mapper.BatchStockMapper;
import com.platform.module.inventory.service.BatchStockService;
import com.platform.module.inventory.vo.BatchStockVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 批次库存服务实现
 *
 * @author platform
 * @since 2026-01-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BatchStockServiceImpl implements BatchStockService {

    private final BatchStockMapper batchStockMapper;

    @Override
    public IPage<BatchStockVO> pageList(Page<BatchStockVO> page, BatchStockQueryDTO query) {
        log.info("分页查询批次库存: page={}, query={}", page.getCurrent(), query);
        return batchStockMapper.selectBatchStockPage(page, query);
    }

    @Override
    public BatchStockVO getByBatchNo(String batchNo) {
        log.info("查询批次库存详情: batchNo={}", batchNo);
        return batchStockMapper.selectBatchStockByNo(batchNo);
    }

    @Override
    public List<BatchStockVO> listByProduct(Long productId, Long warehouseId, Long legalEntityId) {
        log.info("查询商品批次库存: productId={}, warehouseId={}, legalEntityId={}", 
                productId, warehouseId, legalEntityId);
        return batchStockMapper.selectByProduct(productId, warehouseId, legalEntityId);
    }

    @Override
    public List<BatchStockVO> getExpiringBatches(Long warehouseId, Long legalEntityId, Integer days) {
        if (days == null || days <= 0) {
            days = 7; // 默认7天
        }
        log.info("查询即将过期批次: warehouseId={}, legalEntityId={}, days={}", 
                warehouseId, legalEntityId, days);
        
        LocalDate expiryDate = LocalDate.now();
        return batchStockMapper.selectExpiringBatches(warehouseId, legalEntityId, days, expiryDate);
    }

    @Override
    public List<BatchStockVO> getExpiredBatches(Long warehouseId, Long legalEntityId) {
        log.info("查询已过期批次: warehouseId={}, legalEntityId={}", warehouseId, legalEntityId);
        LocalDate today = LocalDate.now();
        return batchStockMapper.selectExpiredBatches(warehouseId, legalEntityId, today);
    }

    @Override
    public List<BatchStockVO> getAgingBatches(Long warehouseId, Long legalEntityId, Integer days) {
        if (days == null || days <= 0) {
            days = 60; // 默认60天
        }
        log.info("查询库龄超标批次: warehouseId={}, legalEntityId={}, days={}", 
                warehouseId, legalEntityId, days);
        return batchStockMapper.selectAgingBatches(warehouseId, legalEntityId, days);
    }

    @Override
    public BatchStockSummary getSummary(BatchStockQueryDTO query) {
        log.info("查询批次库存统计: query={}", query);
        Map<String, Object> map = batchStockMapper.selectBatchStockSummary(query);
        
        BatchStockSummary summary = new BatchStockSummary();
        summary.setTotalBatches(((Number) map.get("total_batches")).intValue());
        summary.setAvailableBatches(((Number) map.get("available_batches")).intValue());
        summary.setExpiringBatches(((Number) map.get("expiring_batches")).intValue());
        summary.setExpiredBatches(((Number) map.get("expired_batches")).intValue());
        summary.setTotalQuantity(new BigDecimal(map.get("total_quantity").toString()));
        summary.setAvailableQuantity(new BigDecimal(map.get("available_quantity").toString()));
        summary.setTotalAmount(new BigDecimal(map.get("total_amount").toString()));
        
        return summary;
    }
}
