package com.platform.module.multiwarehouse.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.multiwarehouse.dto.SmartRoutingRequest;
import com.platform.module.multiwarehouse.dto.SmartRoutingResponse;
import com.platform.module.multiwarehouse.entity.StockRoutingLog;
import com.platform.module.multiwarehouse.entity.StockRoutingRule;
import com.platform.module.multiwarehouse.entity.WarehouseStockView;
import com.platform.module.multiwarehouse.mapper.StockRoutingLogMapper;
import com.platform.module.multiwarehouse.mapper.StockRoutingRuleMapper;
import com.platform.module.multiwarehouse.mapper.WarehouseStockViewMapper;
import com.platform.module.multiwarehouse.service.MultiWarehouseService;
import com.platform.module.multiwarehouse.util.HaversineUtil;
import com.platform.module.multiwarehouse.vo.RoutingResultVO;
import com.platform.module.multiwarehouse.vo.WarehouseStockSummaryVO;
import com.platform.module.presale.entity.VirtualWarehouse;
import com.platform.module.presale.entity.VirtualWarehouseQuota;
import com.platform.module.presale.mapper.VirtualWarehouseMapper;
import com.platform.module.presale.mapper.VirtualWarehouseQuotaMapper;
import com.platform.module.system.entity.Warehouse;
import com.platform.module.system.mapper.WarehouseMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MultiWarehouseServiceImpl implements MultiWarehouseService {

    private final WarehouseStockViewMapper stockViewMapper;
    private final StockRoutingRuleMapper routingRuleMapper;
    private final StockRoutingLogMapper routingLogMapper;
    private final StockMapper stockMapper;
    private final WarehouseMapper warehouseMapper;
    private final VirtualWarehouseQuotaMapper virtualQuotaMapper;
    private final VirtualWarehouseMapper virtualWarehouseMapper;

    // =====================================================================
    // 库存视图同步
    // =====================================================================

    @Override
    @Transactional
    public void syncStockView(Long warehouseId, Long productId) {
        // 聚合 stock 表中该仓库该商品的所有批次
        LambdaQueryWrapper<Stock> qw = new LambdaQueryWrapper<Stock>()
            .eq(Stock::getWarehouseId, warehouseId)
            .eq(Stock::getProductId, productId);
        List<Stock> stocks = stockMapper.selectList(qw);

        int total = 0, avail = 0, locked = 0, inTransit = 0;
        for (Stock s : stocks) {
            total     += s.getTotalQuantity()     != null ? s.getTotalQuantity()     : 0;
            avail     += s.getAvailableQuantity() != null ? s.getAvailableQuantity() : 0;
            locked    += s.getLockedQuantity()    != null ? s.getLockedQuantity()    : 0;
            inTransit += s.getInTransitQuantity() != null ? s.getInTransitQuantity() : 0;
        }

        // 虚拟仓：叠加预售占用量
        int presaleQty = 0;
        LambdaQueryWrapper<VirtualWarehouseQuota> vqw = new LambdaQueryWrapper<VirtualWarehouseQuota>()
            .eq(VirtualWarehouseQuota::getWarehouseId, warehouseId)
            .eq(VirtualWarehouseQuota::getProductId, productId);
        List<VirtualWarehouseQuota> quotas = virtualQuotaMapper.selectList(vqw);
        for (VirtualWarehouseQuota q : quotas) {
            presaleQty += q.getReservedQty() != null ? q.getReservedQty() : 0;
        }

        // 查询仓库名称
        Warehouse wh = warehouseMapper.selectById(warehouseId);
        String whName = wh != null ? wh.getWarehouseName() : null;
        String whCat  = wh != null ? wh.getWarehouseCategory() : null;

        // Upsert
        LambdaQueryWrapper<WarehouseStockView> existQw = new LambdaQueryWrapper<WarehouseStockView>()
            .eq(WarehouseStockView::getWarehouseId, warehouseId)
            .eq(WarehouseStockView::getProductId, productId);
        WarehouseStockView view = stockViewMapper.selectOne(existQw);
        if (view == null) {
            view = new WarehouseStockView();
            view.setWarehouseId(warehouseId);
            view.setProductId(productId);
        }
        view.setWarehouseName(whName);
        view.setWarehouseCategory(whCat);
        view.setTotalQty(total);
        view.setAvailableQty(avail);
        view.setLockedQty(locked);
        view.setInTransitQty(inTransit);
        view.setPresaleQty(presaleQty);
        view.setUpdateTime(LocalDateTime.now());

        if (view.getId() == null) {
            stockViewMapper.insert(view);
        } else {
            stockViewMapper.updateById(view);
        }
    }

    @Override
    @Transactional
    @Scheduled(fixedDelay = 600_000) // 每10分钟全量同步一次
    public void syncAllStockViews() {
        log.info("[MultiWarehouse] Starting full stock view sync...");
        List<Stock> allStocks = stockMapper.selectList(null);
        allStocks.stream()
            .collect(java.util.stream.Collectors.groupingBy(
                s -> s.getWarehouseId() + "_" + s.getProductId()))
            .forEach((key, list) -> {
                Stock first = list.get(0);
                try {
                    syncStockView(first.getWarehouseId(), first.getProductId());
                } catch (Exception e) {
                    log.warn("[MultiWarehouse] Sync failed for warehouseId={} productId={}: {}",
                        first.getWarehouseId(), first.getProductId(), e.getMessage());
                }
            });
        log.info("[MultiWarehouse] Full stock view sync completed.");
    }

    // =====================================================================
    // 查询
    // =====================================================================

    @Override
    public List<WarehouseStockSummaryVO> getWarehouseStockSummary(String category, String city, Long parentId) {
        return stockViewMapper.queryWarehouseStockSummary(category, city, parentId);
    }

    @Override
    public IPage<WarehouseStockView> pageStockDetail(Page<WarehouseStockView> page,
            Long warehouseId, String category, String productCode, String productName, Boolean lowStock) {
        return stockViewMapper.pageWarehouseStock(page, warehouseId, category, productCode, productName, lowStock);
    }

    @Override
    public List<WarehouseStockSummaryVO> getProductDistribution(Long productId) {
        // 查找该商品在所有仓库的分布（包含总仓→前置仓→虚拟仓）
        LambdaQueryWrapper<WarehouseStockView> qw = new LambdaQueryWrapper<WarehouseStockView>()
            .eq(WarehouseStockView::getProductId, productId)
            .orderByAsc(WarehouseStockView::getWarehouseCategory);
        List<WarehouseStockView> views = stockViewMapper.selectList(qw);
        return views.stream().map(v -> {
            WarehouseStockSummaryVO vo = new WarehouseStockSummaryVO();
            vo.setId(v.getWarehouseId());
            vo.setWarehouseName(v.getWarehouseName());
            vo.setWarehouseCategory(v.getWarehouseCategory());
            vo.setTotalQty((long)(v.getTotalQty() != null ? v.getTotalQty() : 0));
            vo.setAvailableQty((long)(v.getAvailableQty() != null ? v.getAvailableQty() : 0));
            vo.setLockedQty((long)(v.getLockedQty() != null ? v.getLockedQty() : 0));
            vo.setInTransitQty((long)(v.getInTransitQty() != null ? v.getInTransitQty() : 0));
            vo.setPresaleQty((long)(v.getPresaleQty() != null ? v.getPresaleQty() : 0));
            vo.setTransferableQty((long)(v.getTransferableQty() != null ? v.getTransferableQty() : 0));
            return vo;
        }).collect(java.util.stream.Collectors.toList());
    }

    // =====================================================================
    // 寻源路由引擎
    // =====================================================================

    @Override
    @Transactional
    public RoutingResultVO triggerRouting(Long sourceWarehouseId, Long productId,
            Integer requestedQty, String triggerSource) {

        RoutingResultVO result = new RoutingResultVO();
        result.setSourceWarehouseId(sourceWarehouseId);
        result.setProductId(productId);
        result.setRequestedQty(requestedQty);

        // 1. 查询发起仓库信息
        Warehouse srcWh = warehouseMapper.selectById(sourceWarehouseId);
        if (srcWh == null) {
            result.setStatus("NO_SOURCE_WAREHOUSE");
            result.setMessage("Source warehouse not found: " + sourceWarehouseId);
            return result;
        }
        result.setSourceWarehouseName(srcWh.getWarehouseName());

        // 2. 查找最优路由规则（按优先级）
        LambdaQueryWrapper<StockRoutingRule> ruleQw = new LambdaQueryWrapper<StockRoutingRule>()
            .eq(StockRoutingRule::getStatus, 1)
            .and(w -> w
                .eq(StockRoutingRule::getSourceWarehouseCategory, srcWh.getWarehouseCategory())
                .or()
                .isNull(StockRoutingRule::getSourceWarehouseCategory))
            .and(w -> w
                .eq(StockRoutingRule::getSourceWarehouseId, sourceWarehouseId)
                .or()
                .isNull(StockRoutingRule::getSourceWarehouseId))
            .orderByAsc(StockRoutingRule::getPriority);
        List<StockRoutingRule> rules = routingRuleMapper.selectList(ruleQw);

        if (rules.isEmpty()) {
            result.setStatus("RULE_NOT_FOUND");
            result.setMessage("No routing rule found for warehouse: " + srcWh.getWarehouseName());
            return result;
        }

        StockRoutingRule bestRule = rules.get(0);

        // 3. 确定目标总仓：规则中有固定目标仓时直接用；否则按 Haversine 自动选最近物理仓
        Warehouse tgtWh;
        if (bestRule.getTargetWarehouseId() != null) {
            tgtWh = warehouseMapper.selectById(bestRule.getTargetWarehouseId());
        } else {
            // 自动选最近物理仓（PHYSICAL category）
            List<Warehouse> physicals = warehouseMapper.selectList(
                new LambdaQueryWrapper<Warehouse>()
                    .eq(Warehouse::getWarehouseCategory, "PHYSICAL")
                    .eq(Warehouse::getStatus, 1));
            if (physicals.isEmpty()) {
                result.setStatus("NO_TARGET_WAREHOUSE");
                result.setMessage("No physical warehouse available for auto-selection");
                return result;
            }
            // 若源仓有经纬度，选 Haversine 最近的物理仓；否则取第一个
            if (srcWh.getLatitude() != null && srcWh.getLongitude() != null) {
                tgtWh = physicals.stream()
                    .filter(w -> w.getLatitude() != null && w.getLongitude() != null)
                    .min(Comparator.comparingDouble(w ->
                        HaversineUtil.distanceKm(srcWh.getLatitude(), srcWh.getLongitude(),
                            w.getLatitude(), w.getLongitude())))
                    .orElse(physicals.get(0));
            } else {
                tgtWh = physicals.get(0);
            }
            log.info("[Routing] Auto-selected nearest physical warehouse: {} ({}) for source: {}",
                tgtWh.getWarehouseCode(), tgtWh.getWarehouseName(), srcWh.getWarehouseCode());
        }
        if (tgtWh == null) {
            result.setStatus("NO_TARGET_WAREHOUSE");
            result.setMessage("Target warehouse not found: " + bestRule.getTargetWarehouseId());
            return result;
        }
        result.setTargetWarehouseId(tgtWh.getId());
        result.setTargetWarehouseName(tgtWh.getWarehouseName());

        LambdaQueryWrapper<WarehouseStockView> svQw = new LambdaQueryWrapper<WarehouseStockView>()
            .eq(WarehouseStockView::getWarehouseId, tgtWh.getId())  // fix: use tgtWh.getId() not bestRule.getTargetWarehouseId() (may be null for auto-selected)
            .eq(WarehouseStockView::getProductId, productId);
        WarehouseStockView targetStock = stockViewMapper.selectOne(svQw);
        int targetAvail = targetStock != null && targetStock.getAvailableQty() != null
            ? targetStock.getAvailableQty() : 0;

        if (targetAvail <= 0) {
            result.setStatus("NO_STOCK");
            result.setMessage("Target warehouse has no available stock. Available: " + targetAvail);
            saveRoutingLog(bestRule, sourceWarehouseId, srcWh.getWarehouseName(),
                tgtWh.getId(), tgtWh.getWarehouseName(), productId, requestedQty, "NO_STOCK", triggerSource, null, null);
            return result;
        }

        // 4. 确定实际可调拨数量
        int actualQty = Math.min(requestedQty,
            bestRule.getReplenishQty() != null ? bestRule.getReplenishQty() : requestedQty);
        actualQty = Math.min(actualQty, targetAvail);

        // 5. 生成寻源日志，状态 PENDING（等待审批后生成调拨单）
        String logNo = saveRoutingLog(bestRule, sourceWarehouseId, srcWh.getWarehouseName(),
            tgtWh.getId(), tgtWh.getWarehouseName(), productId, actualQty, "PENDING", triggerSource, null, null);

        result.setLogNo(logNo);
        result.setStatus("PENDING");
        result.setMessage("Routing request created, pending approval. Requested: " + actualQty
            + " (target available: " + targetAvail + ")");
        return result;
    }

    // =====================================================================
    // Phase E4: 精准触发单个前置仓的自动补货
    // =====================================================================

    @Override
    @Transactional
    public int autoReplenishForWarehouse(Long warehouseId) {
        Warehouse wh = warehouseMapper.selectById(warehouseId);
        if (wh == null) {
            log.warn("[E4-Replenish] Warehouse not found: {}", warehouseId);
            return 0;
        }
        String category = wh.getWarehouseCategory();
        if (!"FORWARD".equals(category) && !"VIRTUAL".equals(category)) {
            log.warn("[E4-Replenish] Warehouse {} is not FORWARD or VIRTUAL, category={}", warehouseId, category);
            return 0;
        }

        // 查询该仓库所有低库存商品（available_qty <= replenish_threshold）
        List<WarehouseStockView> lowStockItems = stockViewMapper.selectList(
            new LambdaQueryWrapper<WarehouseStockView>()
                .eq(WarehouseStockView::getWarehouseId, warehouseId)
                .apply("replenish_threshold > 0 AND available_qty <= replenish_threshold")
        );

        if (lowStockItems.isEmpty()) {
            log.info("[E4-Replenish] Warehouse {} ({}) has no low-stock items, skip.", warehouseId, wh.getWarehouseCode());
            return 0;
        }

        int count = 0;
        for (WarehouseStockView item : lowStockItems) {
            try {
                int replenishQty = item.getReplenishThreshold() != null
                    ? Math.max(item.getReplenishThreshold() * 3, 50) : 150;
                RoutingResultVO r = triggerRouting(warehouseId, item.getProductId(), replenishQty, "E4_MANUAL");
                if ("PENDING".equals(r.getStatus())) {
                    count++;
                    log.info("[E4-Replenish] Triggered replenish: wh={} product={} qty={}",
                        wh.getWarehouseCode(), item.getProductId(), replenishQty);
                }
            } catch (Exception e) {
                log.warn("[E4-Replenish] Failed for wh={} product={}: {}",
                    warehouseId, item.getProductId(), e.getMessage());
            }
        }
        log.info("[E4-Replenish] Warehouse {} replenish scan done, created {} requests.", wh.getWarehouseCode(), count);
        return count;
    }

    @Override
    @Scheduled(fixedDelay = 300_000) // 每5分钟自动扫描
    public int autoRouting() {
        log.info("[MultiWarehouse] Auto routing scan started...");
        AtomicInteger count = new AtomicInteger(0);

        // 查询所有库存低于阈值的前置仓/虚拟仓商品
        List<WarehouseStockView> lowStockItems = stockViewMapper.selectList(
            new LambdaQueryWrapper<WarehouseStockView>()
                .in(WarehouseStockView::getWarehouseCategory, "FORWARD", "VIRTUAL")
                .apply("available_qty <= replenish_threshold AND replenish_threshold > 0")
        );

        for (WarehouseStockView item : lowStockItems) {
            try {
                int replenishQty = Math.max(item.getReplenishThreshold() * 3, 50);
                RoutingResultVO r = triggerRouting(
                    item.getWarehouseId(), item.getProductId(), replenishQty, "AUTO_SCAN");
                if ("PENDING".equals(r.getStatus())) count.incrementAndGet();
            } catch (Exception e) {
                log.warn("[AutoRouting] Failed for wh={} product={}: {}",
                    item.getWarehouseId(), item.getProductId(), e.getMessage());
            }
        }
        log.info("[MultiWarehouse] Auto routing scan done, created {} routing requests.", count.get());
        return count.get();
    }

    @Override
    @Transactional
    public void approveRouting(Long logId, Integer approvedQty, String operator) {
        StockRoutingLog routingLog = routingLogMapper.selectById(logId);
        if (routingLog == null) throw new RuntimeException("Routing log not found: " + logId);
        if (!"PENDING".equals(routingLog.getStatus()))
            throw new RuntimeException("Routing log is not in PENDING status: " + routingLog.getStatus());

        routingLog.setApprovedQty(approvedQty);
        routingLog.setOperator(operator);
        routingLog.setStatus("APPROVED");
        routingLogMapper.updateById(routingLog);

        // 生成内部调拨单号并更新日志状态为 COMPLETED
        String transferNo = "TRF" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
            + String.format("%04d", (int)(Math.random() * 10000));
        routingLog.setTransferNo(transferNo);
        routingLog.setStatus("COMPLETED");
        routingLog.setUpdateTime(LocalDateTime.now());
        routingLogMapper.updateById(routingLog);

        log.info("[MultiWarehouse] Routing log {} approved and transfer created: transferNo={}, qty={}, operator={}",
            logId, transferNo, approvedQty, operator);
    }

    // =====================================================================
    // 路由规则管理
    // =====================================================================

    @Override
    public List<StockRoutingRule> listRules(String category, Integer status) {
        LambdaQueryWrapper<StockRoutingRule> qw = new LambdaQueryWrapper<StockRoutingRule>()
            .eq(category != null && !category.isEmpty(), StockRoutingRule::getSourceWarehouseCategory, category)
            .eq(status != null, StockRoutingRule::getStatus, status)
            .orderByAsc(StockRoutingRule::getPriority);
        return routingRuleMapper.selectList(qw);
    }

    @Override
    @Transactional
    public StockRoutingRule saveRule(StockRoutingRule rule) {
        if (rule.getId() == null) {
            routingRuleMapper.insert(rule);
        } else {
            routingRuleMapper.updateById(rule);
        }
        return rule;
    }

    @Override
    public void deleteRule(Long id) {
        routingRuleMapper.deleteById(id);
    }

    // =====================================================================
    // 寻源日志
    // =====================================================================

    @Override
    public IPage<StockRoutingLog> pageRoutingLogs(Page<StockRoutingLog> page,
            Long sourceWarehouseId, Long productId, String status) {
        LambdaQueryWrapper<StockRoutingLog> qw = new LambdaQueryWrapper<StockRoutingLog>()
            .eq(sourceWarehouseId != null, StockRoutingLog::getSourceWarehouseId, sourceWarehouseId)
            .eq(productId != null, StockRoutingLog::getProductId, productId)
            .eq(status != null && !status.isEmpty(), StockRoutingLog::getStatus, status)
            .orderByDesc(StockRoutingLog::getCreateTime);
        return routingLogMapper.selectPage(page, qw);
    }

    // =====================================================================
    // 私有工具方法
    // =====================================================================

    private String saveRoutingLog(StockRoutingRule rule, Long srcWhId, String srcWhName,
            Long tgtWhId, String tgtWhName, Long productId,
            int requestedQty, String status, String triggerSource,
            Long transferId, String transferNo) {
        String logNo = "RTE" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
            + String.format("%04d", (int)(Math.random() * 10000));
        StockRoutingLog logEntry = new StockRoutingLog();
        logEntry.setLogNo(logNo);
        logEntry.setRuleId(rule != null ? rule.getId() : null);
        logEntry.setTriggerType("AUTO");
        logEntry.setTriggerSource(triggerSource);
        logEntry.setSourceWarehouseId(srcWhId);
        logEntry.setSourceWarehouseName(srcWhName);
        logEntry.setTargetWarehouseId(tgtWhId);
        logEntry.setTargetWarehouseName(tgtWhName);
        logEntry.setProductId(productId);
        logEntry.setRequestedQty(requestedQty);
        logEntry.setStatus(status);
        logEntry.setTransferId(transferId);
        logEntry.setTransferNo(transferNo);
        logEntry.setCreateTime(LocalDateTime.now());
        logEntry.setUpdateTime(LocalDateTime.now());
        routingLogMapper.insert(logEntry);
        return logNo;
    }

    // =====================================================================
    // Phase E: 智能路由引擎（Haversine距离 + 前置仓优先 + 虚拟仓映射）
    // =====================================================================

    /**
     * 路由得分计算规则（越高越优先）：
     * - 基础分：前置仓(FORWARD) 100分，总仓(PHYSICAL) 60分，虚拟仓(VIRTUAL) 50分
     * - 距离加成：前置仓在服务半径内 +50分；每减少10km +1分（最多+40分）
     * - 库存充足加成：能满足全部需求 +20分
     * - 虚拟仓感知：有绑定实体仓 +10分；纯虚拟无实体仓 -20分
     */
    private static final double SCORE_FORWARD_BASE    = 100.0;
    private static final double SCORE_PHYSICAL_BASE   = 60.0;
    private static final double SCORE_VIRTUAL_BASE    = 50.0;
    private static final double SCORE_IN_RADIUS_BONUS = 50.0;
    private static final double SCORE_STOCK_BONUS     = 20.0;
    private static final double SCORE_VIRTUAL_MAPPED  = 10.0;
    private static final double SCORE_VIRTUAL_UNMAPPED = -20.0;

    @Override
    public SmartRoutingResponse smartRoute(SmartRoutingRequest request) {
        SmartRoutingResponse response = new SmartRoutingResponse();

        if (request == null || request.getProducts() == null || request.getProducts().isEmpty()) {
            response.setSuccess(false);
            response.setErrorMessage("Request or products is empty");
            return response;
        }

        boolean hasCoords = (request.getRecipientLat() != null && request.getRecipientLon() != null);
        log.info("[SmartRoute] orderId={} city={} coords={} products={}",
            request.getOrderId(), request.getRecipientCity(), hasCoords,
            request.getProducts().size());

        // 1. 加载所有前置仓（含经纬度）
        List<Warehouse> forwardWarehouses = warehouseMapper.selectList(
            new LambdaQueryWrapper<Warehouse>()
                .eq(Warehouse::getWarehouseCategory, "FORWARD")
                .eq(Warehouse::getStatus, 1));

        // 2. 加载所有总仓（物理仓）
        List<Warehouse> physicalWarehouses = warehouseMapper.selectList(
            new LambdaQueryWrapper<Warehouse>()
                .eq(Warehouse::getWarehouseCategory, "PHYSICAL")
                .eq(Warehouse::getStatus, 1));

        // 3. 加载所有虚拟仓（通过 VirtualWarehouse 表获取绑定实体仓）
        List<VirtualWarehouse> virtualWarehouses;
        try {
            virtualWarehouses = virtualWarehouseMapper.selectList(
                new LambdaQueryWrapper<VirtualWarehouse>()
                    .eq(VirtualWarehouse::getStatus, "ACTIVE"));
        } catch (Exception e) {
            log.warn("[SmartRoute] virtual_warehouse query failed (table may not exist): {}", e.getMessage());
            virtualWarehouses = Collections.emptyList();
        }

        // 4. 对每个仓库计算得分和可分配量
        List<SmartRoutingResponse.WarehouseCandidate> candidates = new ArrayList<>();

        // 4a. 前置仓评分
        for (Warehouse fw : forwardWarehouses) {
            SmartRoutingResponse.WarehouseCandidate candidate = buildCandidate(
                fw, request, hasCoords, "FORWARD");
            candidates.add(candidate);
        }

        // 4b. 总仓评分（同样参与 Haversine 距离计算，有坐标时计算距离加成）
        for (Warehouse pw : physicalWarehouses) {
            SmartRoutingResponse.WarehouseCandidate candidate = buildCandidate(
                pw, request, hasCoords, "PHYSICAL"); // 总仓也使用距离计算
            candidates.add(candidate);
        }

        // 4c. 虚拟仓评分（映射到绑定实体仓）
        for (VirtualWarehouse vw : virtualWarehouses) {
            SmartRoutingResponse.WarehouseCandidate candidate = buildVirtualCandidate(
                vw, request);
            candidates.add(candidate);
        }

        // 5. 按路由得分降序排序
        candidates.sort(Comparator.comparingDouble(
            (SmartRoutingResponse.WarehouseCandidate c) -> c.getRoutingScore()).reversed());

        // 6. 选出得分最高（有库存）的作为最优方案
        SmartRoutingResponse.WarehouseCandidate best = candidates.stream()
            .filter(c -> c.getCanFulfillAll() != null && c.getCanFulfillAll())
            .findFirst()
            .orElse(candidates.isEmpty() ? null : candidates.get(0));

        // 7. 判断是否需要拆单
        boolean needSplit = best == null || (best.getCanFulfillAll() != null && !best.getCanFulfillAll());

        response.setSuccess(!candidates.isEmpty());
        response.setNeedSplit(needSplit);
        response.setCandidates(candidates);
        response.setBestCandidate(best);
        response.setRoutingStrategy(buildStrategyDesc(hasCoords, best));

        log.info("[SmartRoute] orderId={} candidates={} best={} needSplit={}",
            request.getOrderId(), candidates.size(),
            best != null ? best.getWarehouseCode() : "none", needSplit);

        return response;
    }

    @Override
    public List<SmartRoutingResponse.WarehouseCandidate> listNearbyForwardWarehouses(
            double lat, double lon, Double radiusLimit) {
        List<Warehouse> forwardWarehouses = warehouseMapper.selectList(
            new LambdaQueryWrapper<Warehouse>()
                .eq(Warehouse::getWarehouseCategory, "FORWARD")
                .eq(Warehouse::getStatus, 1));

        List<SmartRoutingResponse.WarehouseCandidate> result = new ArrayList<>();
        for (Warehouse fw : forwardWarehouses) {
            if (fw.getLatitude() == null || fw.getLongitude() == null) continue;
            double dist = HaversineUtil.distanceKm(fw.getLatitude(), fw.getLongitude(),
                new java.math.BigDecimal(String.valueOf(lat)),
                new java.math.BigDecimal(String.valueOf(lon)));
            if (radiusLimit != null && dist > radiusLimit) continue;

            SmartRoutingResponse.WarehouseCandidate c = new SmartRoutingResponse.WarehouseCandidate();
            c.setWarehouseId(fw.getId());
            c.setWarehouseCode(fw.getWarehouseCode());
            c.setWarehouseName(fw.getWarehouseName());
            c.setWarehouseCategory("FORWARD");
            c.setDistanceKm(dist);
            c.setServiceRadius(fw.getServiceRadius());
            c.setInServiceRadius(dist <= (fw.getServiceRadius() != null ? fw.getServiceRadius() : Double.MAX_VALUE));
            result.add(c);
        }
        result.sort(Comparator.comparingDouble(c -> c.getDistanceKm() != null ? c.getDistanceKm() : Double.MAX_VALUE));
        return result;
    }

    /** 构建前置仓或总仓的候选对象（含库存评估和得分） */
    private SmartRoutingResponse.WarehouseCandidate buildCandidate(
            Warehouse wh, SmartRoutingRequest request,
            boolean calcDistance, String category) {

        SmartRoutingResponse.WarehouseCandidate c = new SmartRoutingResponse.WarehouseCandidate();
        c.setWarehouseId(wh.getId());
        c.setWarehouseCode(wh.getWarehouseCode());
        c.setWarehouseName(wh.getWarehouseName());
        c.setWarehouseCategory(category);
        c.setVirtualType(wh.getVirtualType());
        c.setServiceRadius(wh.getServiceRadius());

        double score = "FORWARD".equals(category) ? SCORE_FORWARD_BASE : SCORE_PHYSICAL_BASE;
        StringBuilder reason = new StringBuilder("base=").append((int)score);

        // 距离计算（前置仓）
        if (calcDistance && wh.getLatitude() != null && wh.getLongitude() != null) {
            double dist = HaversineUtil.distanceKm(
                wh.getLatitude(), wh.getLongitude(),
                new java.math.BigDecimal(String.valueOf(request.getRecipientLat())),
                new java.math.BigDecimal(String.valueOf(request.getRecipientLon())));
            c.setDistanceKm(dist);
            boolean inRadius = (wh.getServiceRadius() == null || dist <= wh.getServiceRadius());
            c.setInServiceRadius(inRadius);
            if (inRadius) {
                score += SCORE_IN_RADIUS_BONUS;
                reason.append(" +radius=50");
                // 距离越近得分越高（最多+40分，步长=10km/分）
                double distBonus = Math.max(0, Math.min(40.0, (100.0 - dist) / 10.0));
                score += distBonus;
                reason.append(String.format(" +dist=%.1f", distBonus));
            }
        } else {
            c.setInServiceRadius(false);
        }

        // 库存评估
        List<SmartRoutingResponse.ProductAllocation> allocations = new ArrayList<>();
        boolean canFulfillAll = true;
        for (SmartRoutingRequest.ProductDemand demand : request.getProducts()) {
            SmartRoutingResponse.ProductAllocation alloc = new SmartRoutingResponse.ProductAllocation();
            alloc.setProductId(demand.getProductId());
            alloc.setProductName(demand.getProductName());
            alloc.setRequired(demand.getQuantity());

            // 查仓库库存快照
            WarehouseStockView view = stockViewMapper.selectOne(
                new LambdaQueryWrapper<WarehouseStockView>()
                    .eq(WarehouseStockView::getWarehouseId, wh.getId())
                    .eq(WarehouseStockView::getProductId, demand.getProductId()));
            int avail = view != null && view.getAvailableQty() != null ? view.getAvailableQty() : 0;
            int allocated = Math.min(demand.getQuantity() != null ? demand.getQuantity() : 0, avail);
            alloc.setAvailable(avail);
            alloc.setAllocated(allocated);
            alloc.setFulfilled(allocated >= (demand.getQuantity() != null ? demand.getQuantity() : 0));
            if (!alloc.getFulfilled()) canFulfillAll = false;
            allocations.add(alloc);
        }
        c.setAllocations(allocations);
        c.setCanFulfillAll(canFulfillAll);

        if (canFulfillAll) {
            score += SCORE_STOCK_BONUS;
            reason.append(" +stock=20");
        }

        c.setRoutingScore(Math.round(score * 10.0) / 10.0);
        c.setScoreReason(reason.toString());
        return c;
    }

    /** 构建虚拟仓候选对象（映射到绑定实体仓） */
    private SmartRoutingResponse.WarehouseCandidate buildVirtualCandidate(
            VirtualWarehouse vw, SmartRoutingRequest request) {

        SmartRoutingResponse.WarehouseCandidate c = new SmartRoutingResponse.WarehouseCandidate();
        c.setWarehouseId(vw.getId());
        c.setWarehouseCode(vw.getWarehouseCode());
        c.setWarehouseName(vw.getWarehouseName());
        c.setWarehouseCategory("VIRTUAL");
        c.setVirtualType(vw.getWarehouseType()); // VirtualWarehouse.warehouseType = PRESALE/SECKILL/GENERAL
        c.setInServiceRadius(false);

        double score = SCORE_VIRTUAL_BASE;
        StringBuilder reason = new StringBuilder("base=50(virtual)");

        // 虚拟仓感知：查是否有绑定实体仓
        Warehouse boundWh = (vw.getPhysicalWarehouseId() != null && vw.getPhysicalWarehouseId() > 0)
            ? warehouseMapper.selectById(vw.getPhysicalWarehouseId()) : null;
        if (boundWh != null) {
            score += SCORE_VIRTUAL_MAPPED;
            reason.append(" +mapped=10(->").append(boundWh.getWarehouseCode()).append(")");
        } else {
            score += SCORE_VIRTUAL_UNMAPPED;
            reason.append(" -unmapped=20");
        }

        // 库存评估（基于虚拟仓配额 getAvailableQuota()）
        List<SmartRoutingResponse.ProductAllocation> allocations = new ArrayList<>();
        boolean canFulfillAll = true;
        for (SmartRoutingRequest.ProductDemand demand : request.getProducts()) {
            SmartRoutingResponse.ProductAllocation alloc = new SmartRoutingResponse.ProductAllocation();
            alloc.setProductId(demand.getProductId());
            alloc.setProductName(demand.getProductName());
            alloc.setRequired(demand.getQuantity());

            // 查虚拟仓配额（取最新有效的配额记录）
            List<VirtualWarehouseQuota> quotas;
            try {
                quotas = virtualQuotaMapper.selectList(
                    new LambdaQueryWrapper<VirtualWarehouseQuota>()
                        .eq(VirtualWarehouseQuota::getWarehouseId, vw.getId())
                        .eq(VirtualWarehouseQuota::getProductId, demand.getProductId()));
            } catch (Exception e) {
                log.warn("[SmartRoute] virtual quota query failed: {}", e.getMessage());
                quotas = Collections.emptyList();
            }
            int avail = quotas.stream()
                .mapToInt(VirtualWarehouseQuota::getAvailableQuota)
                .sum();
            int allocated = Math.min(demand.getQuantity() != null ? demand.getQuantity() : 0, avail);
            alloc.setAvailable(avail);
            alloc.setAllocated(allocated);
            alloc.setFulfilled(allocated >= (demand.getQuantity() != null ? demand.getQuantity() : 0));
            if (!alloc.getFulfilled()) canFulfillAll = false;
            allocations.add(alloc);
        }
        c.setAllocations(allocations);
        c.setCanFulfillAll(canFulfillAll);
        if (canFulfillAll) {
            score += SCORE_STOCK_BONUS;
            reason.append(" +stock=20");
        }

        c.setRoutingScore(Math.round(score * 10.0) / 10.0);
        c.setScoreReason(reason.toString());
        return c;
    }

    /** 生成路由策略说明文字 */
    private String buildStrategyDesc(boolean hasCoords, SmartRoutingResponse.WarehouseCandidate best) {
        if (best == null) return "NO_AVAILABLE_WAREHOUSE";
        String cat = best.getWarehouseCategory();
        if ("FORWARD".equals(cat)) {
            return hasCoords
                ? "FORWARD_NEAREST: Forward warehouse selected by Haversine distance"
                : "FORWARD_DEFAULT: Forward warehouse selected by priority (no coords)";
        } else if ("PHYSICAL".equals(cat)) {
            return "PHYSICAL_FALLBACK: No forward warehouse available, routing to physical warehouse";
        } else {
            return "VIRTUAL_MAPPED: Virtual warehouse selected with stock quota";
        }
    }
}
