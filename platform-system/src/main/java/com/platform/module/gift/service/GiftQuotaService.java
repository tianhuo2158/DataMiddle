package com.platform.module.gift.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.module.gift.entity.GiftDeductionLog;
import com.platform.module.gift.entity.GiftQuotaAllocation;
import com.platform.module.gift.vo.BundleDeductionVO;
import com.platform.module.gift.vo.GiftQuotaSummaryVO;

import java.util.List;
import java.util.Map;

/**
 * 赠品配额管理Service
 */
public interface GiftQuotaService {

    // ── 配额查询 ──────────────────────────────────────────────────

    /** 分页查询配额列表 */
    IPage<GiftQuotaAllocation> pageAlloc(int pageNum, int pageSize,
                                          Long warehouseId, Long productId,
                                          String activityType, String channelTag, Integer status);

    /** 查询配额详情（含扣减流水） */
    GiftQuotaAllocation getAllocDetail(Long allocId);

    /** 各渠道配额使用率汇总 */
    List<GiftQuotaSummaryVO> summarizeByChannel();

    /** 查询某商品在某渠道的可用配额 */
    Integer getAvailableQuota(Long productId, String channelTag);

    // ── 配额管理 ──────────────────────────────────────────────────

    /** 创建配额分配 */
    GiftQuotaAllocation createAlloc(GiftQuotaAllocation alloc);

    /** 追加配额 */
    void addQuota(Long allocId, int addQty, String operator, String remark);

    /** 停用配额 */
    void disableAlloc(Long allocId, String operator);

    // ── 礼盒BOM拆解 ───────────────────────────────────────────────

    /**
     * 预检礼盒BOM赠品配额是否充足
     * 不扣减，仅返回检查结果
     */
    BundleDeductionVO checkBundleGiftQuota(Long bundleProductId, int saleQty, String channelTag);

    /**
     * 礼盒出库时执行BOM拆解 + 赠品配额扣减
     * 原子操作，失败回滚
     */
    BundleDeductionVO executeBundleDeduction(Long bundleProductId, int saleQty,
                                              String channelTag, String orderNo,
                                              String outboundNo, String operator);

    // ── 配额扣减（单品赠品） ───────────────────────────────────────

    /** 预占配额（下单时） */
    void reserveGiftQuota(Long productId, String channelTag, int qty,
                           String orderNo, String operator);

    /** 确认扣减（出库时，同时释放预占） */
    void confirmDeduction(Long productId, String channelTag, int qty,
                          String orderNo, String outboundNo, String operator);

    /** 释放预占（取消订单） */
    void releaseReservation(Long productId, String channelTag, int qty,
                             String orderNo, String operator);

    // ── 流水查询 ──────────────────────────────────────────────────

    List<GiftDeductionLog> getDeductionLogs(Long allocId, int limit);

    List<Map<String, Object>> getDeductionSummary(Long allocId);

    /** 过期配额自动核销（定时任务调用） */
    void expireOverdueAllocations();
}
