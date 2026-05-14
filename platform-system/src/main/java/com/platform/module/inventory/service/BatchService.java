package com.platform.module.inventory.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.dto.BatchQueryDTO;
import com.platform.module.inventory.entity.BatchInfo;
import com.platform.module.inventory.vo.BatchInfoVO;
import com.platform.module.inventory.vo.BatchTraceVO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 批次服务接口
 *
 * @author platform
 * @since 2026-01-07
 */
public interface BatchService {

    /**
     * 生成批次号
     * 规则: PL + YYYYMMDD + 4位流水号
     *
     * @return 批次号
     */
    String generateBatchNo();

    /**
     * 创建批次
     *
     * @param productId       商品ID
     * @param productCode     商品编码
     * @param productName     商品名称
     * @param warehouseId     仓库ID
     * @param legalEntityId   法人主体ID
     * @param inboundQty      入库数量
     * @param inboundDate     入库日期
     * @param productionDate  生产日期
     * @param expiryDate      过期日期
     * @param supplierId      供应商ID
     * @param purchaseOrderNo 采购订单号
     * @param unitCost        单位成本
     * @return 批次信息
     */
    BatchInfo createBatch(Long productId, String productCode, String productName,
                          Long warehouseId, Long legalEntityId,
                          BigDecimal inboundQty, LocalDateTime inboundDate,
                          LocalDate productionDate, LocalDate expiryDate,
                          Long supplierId, String purchaseOrderNo, BigDecimal unitCost);

    /**
     * 分页查询批次列表
     *
     * @param page  分页对象
     * @param query 查询条件
     * @return 批次列表
     */
    IPage<BatchInfoVO> pageList(Page<BatchInfoVO> page, BatchQueryDTO query);

    /**
     * 根据批次号查询详情
     *
     * @param batchNo 批次号
     * @return 批次详情
     */
    BatchInfoVO getByBatchNo(String batchNo);

    /**
     * 查询批次追溯记录
     *
     * @param batchNo 批次号
     * @return 追溯记录列表
     */
    List<BatchTraceVO> getTraceByBatchNo(String batchNo);

    /**
     * 查询即将过期批次
     *
     * @param days 天数 (默认7天)
     * @return 即将过期批次列表
     */
    List<BatchInfoVO> getExpiringBatches(Integer days);

    /**
     * 查询可用批次列表 (用于FIFO出库)
     *
     * @param productId     商品ID
     * @param warehouseId   仓库ID
     * @param legalEntityId 法人主体ID
     * @return 可用批次列表
     */
    List<BatchInfo> getAvailableBatches(Long productId, Long warehouseId, Long legalEntityId);

    /**
     * 记录批次追溯
     *
     * @param batchNo       批次号
     * @param traceType     追溯类型: 1-入库 2-出库 3-锁定 4-释放 5-盘点
     * @param docType       单据类型
     * @param docNo         单据号
     * @param quantity      数量
     * @param operator      操作人
     * @param remark        备注
     */
    void addTrace(String batchNo, Integer traceType, String docType, String docNo,
                  BigDecimal quantity, String operator, String remark);

    /**
     * 更新批次数量
     *
     * @param batchNo      批次号
     * @param availableQty 可用数量增量
     * @param lockedQty    锁定数量增量
     * @param outboundQty  出库数量增量
     */
    void updateBatchQty(String batchNo, BigDecimal availableQty,
                        BigDecimal lockedQty, BigDecimal outboundQty);

    /**
     * 检查并更新过期批次状态
     */
    void checkAndUpdateExpiredBatches();
}
