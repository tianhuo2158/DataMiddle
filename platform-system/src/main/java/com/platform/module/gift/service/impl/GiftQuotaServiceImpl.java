package com.platform.module.gift.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.gift.entity.GiftDeductionLog;
import com.platform.module.gift.entity.GiftQuotaAllocation;
import com.platform.module.gift.mapper.GiftDeductionLogMapper;
import com.platform.module.gift.mapper.GiftQuotaAllocationMapper;
import com.platform.module.gift.service.GiftQuotaService;
import com.platform.module.gift.vo.BundleDeductionVO;
import com.platform.module.gift.vo.GiftQuotaSummaryVO;
import com.platform.module.masterdata.entity.Bom;
import com.platform.module.masterdata.entity.BomDetail;
import com.platform.module.masterdata.mapper.BomDetailMapper;
import com.platform.module.masterdata.mapper.BomMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GiftQuotaServiceImpl extends ServiceImpl<GiftQuotaAllocationMapper, GiftQuotaAllocation>
        implements GiftQuotaService {

    private final GiftQuotaAllocationMapper allocMapper;
    private final GiftDeductionLogMapper logMapper;
    private final BomMapper bomMapper;
    private final BomDetailMapper bomDetailMapper;

    // ─── 配额查询 ──────────────────────────────────────────────────

    @Override
    public IPage<GiftQuotaAllocation> pageAlloc(int pageNum, int pageSize,
                                                 Long warehouseId, Long productId,
                                                 String activityType, String channelTag, Integer status) {
        return allocMapper.selectPage(new Page<>(pageNum, pageSize),
                warehouseId, productId, activityType, channelTag, status);
    }

    @Override
    public GiftQuotaAllocation getAllocDetail(Long allocId) {
        return allocMapper.selectById(allocId);
    }

    @Override
    public List<GiftQuotaSummaryVO> summarizeByChannel() {
        List<Map<String, Object>> rawStats = allocMapper.statsByChannel();
        return rawStats.stream().map(row -> {
            GiftQuotaSummaryVO vo = new GiftQuotaSummaryVO();
            vo.setChannelTag(str(row, "channel_tag"));
            vo.setActivityType(str(row, "activity_type"));
            vo.setChannelLabel(resolveChannelLabel(vo.getChannelTag()));
            vo.setTotalQuota(intVal(row, "totalQuota"));
            vo.setUsedQty(intVal(row, "usedQty"));
            vo.setReservedQty(intVal(row, "reservedQty"));
            vo.setAvailableQty(intVal(row, "availableQty"));
            BigDecimal rate = row.get("usageRate") != null
                    ? new BigDecimal(row.get("usageRate").toString()) : BigDecimal.ZERO;
            vo.setUsageRate(rate);
            vo.setAlertLevel(calcAlertLevel(rate));
            // 查明细
            LambdaQueryWrapper<GiftQuotaAllocation> qw = new LambdaQueryWrapper<GiftQuotaAllocation>()
                    .eq(GiftQuotaAllocation::getChannelTag, vo.getChannelTag())
                    .eq(GiftQuotaAllocation::getIsDeleted, 0)
                    .orderByAsc(GiftQuotaAllocation::getProductId);
            List<GiftQuotaAllocation> allocList = allocMapper.selectList(qw);
            vo.setItems(allocList.stream().map(a -> {
                GiftQuotaSummaryVO.GiftItemVO item = new GiftQuotaSummaryVO.GiftItemVO();
                item.setAllocId(a.getId());
                item.setAllocCode(a.getAllocCode());
                item.setProductId(a.getProductId());
                item.setProductCode(a.getProductCode());
                item.setProductName(a.getProductName());
                item.setWarehouseName(a.getWarehouseName());
                item.setTotalQuota(a.getTotalQuota());
                item.setUsedQty(a.getUsedQty());
                item.setReservedQty(a.getReservedQty());
                item.setAvailableQty(a.getAvailableQtyCalc());
                BigDecimal r = a.getTotalQuota() != null && a.getTotalQuota() > 0
                        ? BigDecimal.valueOf(a.getUsedQty() != null ? a.getUsedQty() : 0)
                              .multiply(BigDecimal.valueOf(100))
                              .divide(BigDecimal.valueOf(a.getTotalQuota()), 2, RoundingMode.HALF_UP)
                        : BigDecimal.ZERO;
                item.setUsageRate(r);
                item.setAlertLevel(calcAlertLevel(r));
                item.setCostPerUnit(a.getCostPerUnit());
                item.setCostCenter(a.getCostCenter());
                item.setQuotaEndTime(a.getQuotaEndTime());
                item.setStatus(a.getStatus());
                return item;
            }).collect(Collectors.toList()));
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public Integer getAvailableQuota(Long productId, String channelTag) {
        GiftQuotaAllocation alloc = allocMapper.findAvailableByProductAndChannel(productId, channelTag);
        return alloc != null ? alloc.getAvailableQtyCalc() : 0;
    }

    // ─── 配额管理 ──────────────────────────────────────────────────

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GiftQuotaAllocation createAlloc(GiftQuotaAllocation alloc) {
        alloc.setAllocCode(genAllocCode());
        alloc.setUsedQty(0);
        alloc.setReservedQty(0);
        alloc.setPhysicalLockedQty(alloc.getTotalQuota() != null ? alloc.getTotalQuota() : 0);
        alloc.setStatus(1);
        allocMapper.insert(alloc);
        return alloc;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addQuota(Long allocId, int addQty, String operator, String remark) {
        GiftQuotaAllocation alloc = allocMapper.selectById(allocId);
        if (alloc == null) throw new RuntimeException("Alloc not found: " + allocId);
        int before = alloc.getAvailableQtyCalc();
        allocMapper.update(null, new LambdaUpdateWrapper<GiftQuotaAllocation>()
                .eq(GiftQuotaAllocation::getId, allocId)
                .setSql("total_quota = total_quota + " + addQty));
        // 记录流水
        writeLog(allocId, null, null, alloc.getProductId(), alloc.getProductName(),
                -addQty, before, before + addQty, "RESERVE", alloc.getChannelTag(),
                alloc.getCostCenter(), operator, "Add quota: " + remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableAlloc(Long allocId, String operator) {
        allocMapper.update(null, new LambdaUpdateWrapper<GiftQuotaAllocation>()
                .eq(GiftQuotaAllocation::getId, allocId)
                .set(GiftQuotaAllocation::getStatus, 0));
    }

    // ─── 礼盒BOM拆解 ───────────────────────────────────────────────

    @Override
    public BundleDeductionVO checkBundleGiftQuota(Long bundleProductId, int saleQty, String channelTag) {
        return buildBundleDeductionVO(bundleProductId, saleQty, channelTag, false, null, null, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BundleDeductionVO executeBundleDeduction(Long bundleProductId, int saleQty,
                                                     String channelTag, String orderNo,
                                                     String outboundNo, String operator) {
        BundleDeductionVO vo = buildBundleDeductionVO(bundleProductId, saleQty, channelTag,
                true, orderNo, outboundNo, operator);
        if (!Boolean.TRUE.equals(vo.getGiftQuotaSufficient())) {
            throw new RuntimeException("Gift quota insufficient: " + vo.getShortageDetail());
        }
        return vo;
    }

    private BundleDeductionVO buildBundleDeductionVO(Long bundleProductId, int saleQty,
                                                      String channelTag, boolean execute,
                                                      String orderNo, String outboundNo, String operator) {
        BundleDeductionVO vo = new BundleDeductionVO();
        vo.setBundleProductId(bundleProductId);
        vo.setSaleQty(saleQty);
        vo.setChannelTag(channelTag);

        // 1. 查礼盒BOM
        Bom bom = bomMapper.selectOne(new LambdaQueryWrapper<Bom>()
                .eq(Bom::getProductId, bundleProductId)
                .eq(Bom::getStatus, 1)
                .eq(Bom::getIsDeleted, 0)
                .orderByDesc(Bom::getBomVersion)
                .last("LIMIT 1"));
        if (bom == null) {
            vo.setGiftQuotaSufficient(true);
            vo.setItems(Collections.emptyList());
            return vo;
        }

        // 2. 查BOM明细中的赠品组件
        List<BomDetail> giftDetails = bomDetailMapper.selectList(
                new LambdaQueryWrapper<BomDetail>()
                        .eq(BomDetail::getBomId, bom.getId())
                        .eq(BomDetail::getIsGiftItem, 1)
                        .eq(BomDetail::getStatus, 1)
                        .eq(BomDetail::getIsDeleted, 0));

        List<BundleDeductionVO.BomItemDeductVO> items = new ArrayList<>();
        boolean allSufficient = true;
        StringBuilder shortage = new StringBuilder();
        BigDecimal totalCost = BigDecimal.ZERO;

        for (BomDetail detail : giftDetails) {
            int needQty = detail.getQuantity() != null
                    ? detail.getQuantity().multiply(BigDecimal.valueOf(saleQty)).intValue()
                    : saleQty;

            GiftQuotaAllocation alloc = allocMapper.findAvailableByProductAndChannel(
                    detail.getMaterialId(), channelTag);

            BundleDeductionVO.BomItemDeductVO item = new BundleDeductionVO.BomItemDeductVO();
            item.setMaterialId(detail.getMaterialId());
            item.setMaterialCode(detail.getMaterialCode());
            item.setMaterialName(detail.getMaterialName());
            item.setIsGiftItem(true);
            item.setQuantityPerBundle(detail.getQuantity());
            item.setNeedDeductQty(needQty);
            item.setCostCenter(detail.getCostCenter());

            if (alloc != null) {
                item.setAllocId(alloc.getId());
                item.setWarehouseId(alloc.getWarehouseId());
                item.setWarehouseName(alloc.getWarehouseName());
                item.setAvailableQty(alloc.getAvailableQtyCalc());
                item.setSufficient(alloc.getAvailableQtyCalc() >= needQty);
                item.setCostPerUnit(alloc.getCostPerUnit());
                if (alloc.getCostPerUnit() != null) {
                    totalCost = totalCost.add(alloc.getCostPerUnit().multiply(BigDecimal.valueOf(needQty)));
                }
            } else {
                item.setAvailableQty(0);
                item.setSufficient(false);
            }

            if (!Boolean.TRUE.equals(item.getSufficient())) {
                allSufficient = false;
                shortage.append(detail.getMaterialName())
                        .append(" need ").append(needQty)
                        .append(" available ").append(item.getAvailableQty()).append("; ");
            }

            // 执行扣减
            if (execute && Boolean.TRUE.equals(item.getSufficient()) && alloc != null) {
                int before = alloc.getAvailableQtyCalc();
                int rows = allocMapper.deductQuota(alloc.getId(), needQty);
                if (rows == 0) throw new RuntimeException("Concurrent deduction failed for: " + detail.getMaterialName());
                writeLog(alloc.getId(), outboundNo, orderNo,
                        detail.getMaterialId(), detail.getMaterialName(),
                        needQty, before, before - needQty,
                        "USE", channelTag, detail.getCostCenter(), operator,
                        "Bundle deduction: " + bundleProductId + " x" + saleQty);
            }
            items.add(item);
        }

        vo.setItems(items);
        vo.setGiftQuotaSufficient(allSufficient);
        vo.setShortageDetail(shortage.toString());
        vo.setTotalGiftCost(totalCost);
        return vo;
    }

    // ─── 单品赠品配额扣减 ──────────────────────────────────────────

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reserveGiftQuota(Long productId, String channelTag, int qty,
                                  String orderNo, String operator) {
        GiftQuotaAllocation alloc = allocMapper.findAvailableByProductAndChannel(productId, channelTag);
        if (alloc == null || alloc.getAvailableQtyCalc() < qty) {
            throw new RuntimeException("Insufficient gift quota for product: " + productId
                    + " channel: " + channelTag + " need: " + qty);
        }
        int before = alloc.getAvailableQtyCalc();
        int rows = allocMapper.reserveQuota(alloc.getId(), qty);
        if (rows == 0) throw new RuntimeException("Reserve failed, concurrent conflict");
        writeLog(alloc.getId(), null, orderNo, productId, null,
                qty, before, before - qty, "RESERVE", channelTag, alloc.getCostCenter(), operator, "Reserve for order");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmDeduction(Long productId, String channelTag, int qty,
                                  String orderNo, String outboundNo, String operator) {
        GiftQuotaAllocation alloc = allocMapper.findAvailableByProductAndChannel(productId, channelTag);
        if (alloc == null) throw new RuntimeException("Alloc not found for product: " + productId);
        // 释放预占 + 增加已用
        allocMapper.releaseReservedQuota(alloc.getId(), qty);
        int before = alloc.getAvailableQtyCalc();
        allocMapper.deductQuota(alloc.getId(), qty);
        writeLog(alloc.getId(), outboundNo, orderNo, productId, null,
                qty, before, before - qty, "USE", channelTag, alloc.getCostCenter(), operator, "Confirm deduction on outbound");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseReservation(Long productId, String channelTag, int qty,
                                    String orderNo, String operator) {
        GiftQuotaAllocation alloc = allocMapper.findAvailableByProductAndChannel(productId, channelTag);
        if (alloc == null) return;
        int before = alloc.getAvailableQtyCalc();
        allocMapper.releaseReservedQuota(alloc.getId(), qty);
        writeLog(alloc.getId(), null, orderNo, productId, null,
                qty, before, before + qty, "RELEASE", channelTag, alloc.getCostCenter(), operator, "Release reservation on cancel");
    }

    // ─── 流水查询 ──────────────────────────────────────────────────

    @Override
    public List<GiftDeductionLog> getDeductionLogs(Long allocId, int limit) {
        return logMapper.findByAllocId(allocId, limit > 0 ? limit : 20);
    }

    @Override
    public List<Map<String, Object>> getDeductionSummary(Long allocId) {
        return logMapper.summaryByAllocId(allocId);
    }

    // ─── 定时任务：过期核销 ────────────────────────────────────────

    @Override
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void expireOverdueAllocations() {
        List<GiftQuotaAllocation> expired = allocMapper.selectList(
                new LambdaQueryWrapper<GiftQuotaAllocation>()
                        .eq(GiftQuotaAllocation::getStatus, 1)
                        .eq(GiftQuotaAllocation::getIsDeleted, 0)
                        .lt(GiftQuotaAllocation::getQuotaEndTime, LocalDateTime.now()));
        for (GiftQuotaAllocation alloc : expired) {
            allocMapper.update(null, new LambdaUpdateWrapper<GiftQuotaAllocation>()
                    .eq(GiftQuotaAllocation::getId, alloc.getId())
                    .set(GiftQuotaAllocation::getStatus, 3));
            if (alloc.getAvailableQtyCalc() > 0) {
                writeLog(alloc.getId(), null, null, alloc.getProductId(), alloc.getProductName(),
                        alloc.getAvailableQtyCalc(), alloc.getAvailableQtyCalc(), 0,
                        "EXPIRE", alloc.getChannelTag(), alloc.getCostCenter(), "system",
                        "Auto expire at quota_end_time");
            }
        }
        log.info("[GiftQuota] Expired {} allocations", expired.size());
    }

    // ─── 内部工具方法 ──────────────────────────────────────────────

    private void writeLog(Long allocId, String outboundNo, String orderNo,
                           Long productId, String productName,
                           int deductQty, int before, int after,
                           String deductType, String channelTag, String costCenter,
                           String operator, String remark) {
        GiftDeductionLog log = new GiftDeductionLog();
        log.setAllocId(allocId);
        log.setOutboundNo(outboundNo);
        log.setOrderNo(orderNo);
        log.setProductId(productId);
        log.setProductName(productName);
        log.setDeductQty(deductQty);
        log.setBeforeQty(before);
        log.setAfterQty(after);
        log.setDeductType(deductType);
        log.setChannelTag(channelTag);
        log.setCostCenter(costCenter);
        log.setOperator(operator);
        log.setRemark(remark);
        logMapper.insert(log);
    }

    private String genAllocCode() {
        return "GQALLOC" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (int) (Math.random() * 9999));
    }

    private String calcAlertLevel(BigDecimal usageRate) {
        if (usageRate == null) return "NORMAL";
        if (usageRate.compareTo(BigDecimal.valueOf(95)) >= 0) return "CRITICAL";
        if (usageRate.compareTo(BigDecimal.valueOf(80)) >= 0) return "WARNING";
        return "NORMAL";
    }

    private String resolveChannelLabel(String channelTag) {
        if (channelTag == null) return "Unknown";
        switch (channelTag) {
            case "CAMPAIGN": return "Big Promotion";
            case "PRESALE": return "Pre-sale";
            case "PRIVATE_DOMAIN": return "Private Domain Mini Program";
            case "OFFLINE": return "Offline Store";
            case "PLATFORM": return "E-commerce Platform";
            default: return channelTag;
        }
    }

    private String str(Map<String, Object> m, String key) {
        Object v = m.get(key);
        return v != null ? v.toString() : null;
    }

    private Integer intVal(Map<String, Object> m, String key) {
        Object v = m.get(key);
        if (v == null) return 0;
        return ((Number) v).intValue();
    }
}
