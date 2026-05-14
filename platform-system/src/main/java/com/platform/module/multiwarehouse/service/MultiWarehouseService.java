package com.platform.module.multiwarehouse.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.multiwarehouse.dto.SmartRoutingRequest;
import com.platform.module.multiwarehouse.dto.SmartRoutingResponse;
import com.platform.module.multiwarehouse.entity.WarehouseStockView;
import com.platform.module.multiwarehouse.entity.StockRoutingRule;
import com.platform.module.multiwarehouse.entity.StockRoutingLog;
import com.platform.module.multiwarehouse.vo.WarehouseStockSummaryVO;
import com.platform.module.multiwarehouse.vo.RoutingResultVO;

import java.util.List;

public interface MultiWarehouseService {

    // ---- 库存视图同步 ----
    /** 同步单仓单品的库存快照 */
    void syncStockView(Long warehouseId, Long productId);
    /** 全量同步所有仓库库存快照 */
    void syncAllStockViews();

    // ---- 查询 ----
    /** 多仓库存概览（各仓库汇总卡片） */
    List<WarehouseStockSummaryVO> getWarehouseStockSummary(String category, String city, Long parentId);

    /** 分页查询指定仓库/类型的商品库存明细 */
    IPage<WarehouseStockView> pageStockDetail(Page<WarehouseStockView> page,
        Long warehouseId, String category, String productCode, String productName, Boolean lowStock);

    /** 查询某商品在全链路的库存分布（总仓→前置仓→虚拟仓） */
    List<WarehouseStockSummaryVO> getProductDistribution(Long productId);

    // ---- 寻源路由 ----
    /** 手动触发寻源：发起仓库库存不足时，按路由规则找总仓调货 */
    RoutingResultVO triggerRouting(Long sourceWarehouseId, Long productId, Integer requestedQty, String triggerSource);

    /** 批量自动寻源（扫描所有低于阈值的前置仓/虚拟仓）*/
    int autoRouting();

    /**
     * Phase E4: 精准触发单个前置仓/虚拟仓的自动补货
     * 扫描该仓库所有低库存商品，按路由规则触发寻源
     *
     * @param warehouseId 仓库ID
     * @return 触发的寻源请求数量
     */
    int autoReplenishForWarehouse(Long warehouseId);

    // ---- 路由规则管理 ----
    List<StockRoutingRule> listRules(String category, Integer status);
    StockRoutingRule saveRule(StockRoutingRule rule);
    void deleteRule(Long id);

    // ---- 寻源日志 ----
    IPage<StockRoutingLog> pageRoutingLogs(Page<StockRoutingLog> page,
        Long sourceWarehouseId, Long productId, String status);
    void approveRouting(Long logId, Integer approvedQty, String operator);

    // ---- Phase E: 智能路由引擎 ----
    /**
     * 智能路由：前置仓优先策略 + Haversine精确距离排序 + 虚拟仓感知
     * 算法：1) 优先选服务半径内距离最近的前置仓；2) 前置仓缺货时降级总仓；3) 虚拟仓映射到绑定实体仓
     *
     * @param request 包含收货地址坐标和商品需求列表
     * @return 推荐仓库列表（按路由得分降序排列）
     */
    SmartRoutingResponse smartRoute(SmartRoutingRequest request);

    /**
     * 查询指定坐标附近的前置仓（按距离升序）
     *
     * @param lat          目标纬度
     * @param lon          目标经度
     * @param radiusLimit  最大距离限制(km)，null=不限
     * @return 前置仓列表，带距离字段
     */
    List<SmartRoutingResponse.WarehouseCandidate> listNearbyForwardWarehouses(
            double lat, double lon, Double radiusLimit);
}
