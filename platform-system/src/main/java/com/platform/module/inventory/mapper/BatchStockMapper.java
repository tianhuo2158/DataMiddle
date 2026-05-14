package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.dto.BatchStockQueryDTO;
import com.platform.module.inventory.entity.BatchInfo;
import com.platform.module.inventory.vo.BatchStockVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * 批次库存Mapper
 *
 * @author platform
 * @since 2026-01-09
 */
@Mapper
public interface BatchStockMapper extends BaseMapper<BatchInfo> {

    /**
     * 分页查询批次库存
     */
    IPage<BatchStockVO> selectBatchStockPage(Page<BatchStockVO> page, @Param("query") BatchStockQueryDTO query);

    /**
     * 查询批次库存详情
     */
    BatchStockVO selectBatchStockByNo(@Param("batchNo") String batchNo);

    /**
     * 查询商品的所有批次库存(按入库日期排序-FIFO)
     */
    List<BatchStockVO> selectByProduct(@Param("productId") Long productId,
                                       @Param("warehouseId") Long warehouseId,
                                       @Param("legalEntityId") Long legalEntityId);

    /**
     * 查询即将过期批次
     */
    List<BatchStockVO> selectExpiringBatches(@Param("warehouseId") Long warehouseId,
                                             @Param("legalEntityId") Long legalEntityId,
                                             @Param("days") Integer days,
                                             @Param("expiryDate") LocalDate expiryDate);

    /**
     * 查询已过期批次
     */
    List<BatchStockVO> selectExpiredBatches(@Param("warehouseId") Long warehouseId,
                                            @Param("legalEntityId") Long legalEntityId,
                                            @Param("today") LocalDate today);

    /**
     * 查询库龄超标批次
     */
    List<BatchStockVO> selectAgingBatches(@Param("warehouseId") Long warehouseId,
                                          @Param("legalEntityId") Long legalEntityId,
                                          @Param("days") Integer days);

    /**
     * 统计批次库存
     */
    java.util.Map<String, Object> selectBatchStockSummary(@Param("query") BatchStockQueryDTO query);
}
