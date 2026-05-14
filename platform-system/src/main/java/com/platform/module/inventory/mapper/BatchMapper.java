package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.dto.BatchQueryDTO;
import com.platform.module.inventory.entity.BatchInfo;
import com.platform.module.inventory.vo.BatchInfoVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 批次信息Mapper接口
 *
 * @author platform
 * @since 2026-01-07
 */
@Mapper
public interface BatchMapper extends BaseMapper<BatchInfo> {

    /**
     * 分页查询批次列表
     *
     * @param page  分页对象
     * @param query 查询条件
     * @return 批次列表
     */
    IPage<BatchInfoVO> pageList(@Param("page") Page<BatchInfoVO> page, @Param("query") BatchQueryDTO query);

    /**
     * 查询可用批次列表 (用于FIFO出库)
     *
     * @param productId   商品ID
     * @param warehouseId 仓库ID
     * @param legalEntityId 法人主体ID
     * @return 可用批次列表 (按入库日期ASC)
     */
    List<BatchInfo> selectAvailableBatches(@Param("productId") Long productId,
                                           @Param("warehouseId") Long warehouseId,
                                           @Param("legalEntityId") Long legalEntityId);

    /**
     * 查询即将过期批次
     *
     * @param days 天数
     * @return 即将过期批次列表
     */
    List<BatchInfoVO> selectExpiringBatches(@Param("days") Integer days);

    /**
     * 根据批次号查询详情
     *
     * @param batchNo 批次号
     * @return 批次详情
     */
    BatchInfoVO selectByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 更新批次数量
     *
     * @param batchNo      批次号
     * @param availableQty 可用数量增量 (可为负)
     * @param lockedQty    锁定数量增量 (可为负)
     * @param outboundQty  出库数量增量
     * @return 影响行数
     */
    int updateBatchQty(@Param("batchNo") String batchNo,
                       @Param("availableQty") java.math.BigDecimal availableQty,
                       @Param("lockedQty") java.math.BigDecimal lockedQty,
                       @Param("outboundQty") java.math.BigDecimal outboundQty);

    /**
     * 获取今日批次号序列
     *
     * @param dateKey 日期键 (YYYYMMDD)
     * @return 序列号
     */
    int getNextBatchSequence(@Param("dateKey") String dateKey);
}
