package com.platform.module.oms.service.routing.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.common.util.HaversineUtil;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.StockMapper;
import com.platform.module.inventory.service.InventoryService;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.ProductMapper;
import com.platform.module.oms.dto.MultiWarehouseRoutingResult;
import com.platform.module.oms.dto.OrderRoutingRequest;
import com.platform.module.oms.dto.OrderRoutingResult;
import com.platform.module.oms.entity.OmsOrder;
import com.platform.module.oms.entity.OmsOrderItem;
import com.platform.module.oms.mapper.OmsOrderItemMapper;
import com.platform.module.oms.service.IOmsOrderService;
import com.platform.module.oms.service.routing.IOrderRoutingService;
import com.platform.module.system.entity.Warehouse;
import com.platform.module.system.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单路由服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderRoutingServiceImpl implements IOrderRoutingService {
    
    private final IOmsOrderService omsOrderService;
    private final OmsOrderItemMapper orderItemMapper;
    private final InventoryService inventoryService;
    private final WarehouseService warehouseService;
    private final ProductMapper productMapper;
    private final StockMapper stockMapper;
    
    // ===== Phase E: 虚拟仓映射（业务场景 -> virtualType） =====
    private static final Map<String, String> SCENE_TO_VIRTUAL_TYPE = new HashMap<>();
    static {
        SCENE_TO_VIRTUAL_TYPE.put("SECKILL",  "CAMPAIGN");
        SCENE_TO_VIRTUAL_TYPE.put("PRESALE",  "PRESALE");
        SCENE_TO_VIRTUAL_TYPE.put("FESTIVAL", "FESTIVAL");
        SCENE_TO_VIRTUAL_TYPE.put("CAMPAIGN", "CAMPAIGN");
    }

    /**
     * 路由订单到最优仓库（Phase E 强化版）
     * 策略优先级：虚拟仓（特殊场景）> 前置仓（距离最近）> 物理仓（兜底）
     */
    @Override
    public OrderRoutingResult routeOrder(OrderRoutingRequest request) {
        log.info("开始订单路由(PhaseE), scene={}, receiver=[{},{},{}], lat={}, lng={}",
                request.getBusinessScene(),
                request.getReceiverProvince(), request.getReceiverCity(), request.getReceiverDistrict(),
                request.getReceiverLatitude(), request.getReceiverLongitude());

        OrderRoutingResult result = new OrderRoutingResult();
        result.setSuccess(false);

        try {
            // 1. 查询启用中的仓库
            LambdaQueryWrapper<Warehouse> whWrapper = new LambdaQueryWrapper<>();
            whWrapper.eq(Warehouse::getStatus, 1);
            List<Warehouse> allWarehouses = warehouseService.list(whWrapper);
            log.info("路由引擎: 查到启用仓库数={}", allWarehouses.size());
            if (allWarehouses.isEmpty()) {
                result.setErrorMessage("No available warehouses in system");
                return result;
            }

            String scene = request.getBusinessScene() == null ? "NORMAL" : request.getBusinessScene().toUpperCase();

            // ── 路径A：特殊业务场景 → 虚拟仓优先 ────────────────────────────
            String targetVirtualType = SCENE_TO_VIRTUAL_TYPE.get(scene);
            if (targetVirtualType != null) {
                List<Warehouse> virtualWarehouses = allWarehouses.stream()
                        .filter(w -> "VIRTUAL".equals(w.getWarehouseCategory())
                                && targetVirtualType.equals(w.getVirtualType()))
                        .collect(Collectors.toList());

                log.info("场景{}命中虚拟仓策略, virtualType={}, 候选数={}", scene, targetVirtualType, virtualWarehouses.size());

                for (Warehouse vw : virtualWarehouses) {
                    // 检查配额：null 视为无限制（不过滤），0 才表示未配置/禁用
                    boolean quotaOk = vw.getQuotaLimit() == null || vw.getQuotaLimit() > 0;
                    if (quotaOk && checkWarehouseStock(vw.getId(), request.getProductCodes())) {
                        return buildRoutingResult(vw, 0.0, calculateFreight(0.0, request.getTotalWeight()),
                                "虚拟仓路由[" + targetVirtualType + "]: 场景=" + scene + ", 仓库=" + vw.getWarehouseName());
                    }
                }
                log.warn("虚拟仓无库存或配额不足，降级至前置仓/物理仓路由, scene={}", scene);
            }

            // ── 路径B：前置仓优先策略 ─────────────────────────────────────────
            List<Warehouse> forwardWarehouses = allWarehouses.stream()
                    .filter(w -> "FORWARD".equals(w.getWarehouseCategory()))
                    .collect(Collectors.toList());

            log.info("路由引擎: 前置仓候选数={}, productCodes={}",
                    forwardWarehouses.size(),
                    request.getProductCodes() == null ? "null" : request.getProductCodes().size());

            List<OrderRoutingResult.WarehouseCandidate> candidates = new ArrayList<>();

            // 先评估前置仓
            for (Warehouse fw : forwardWarehouses) {
                double dist = calcDistance(fw, request);
                // 服务半径过滤：若前置仓设置了服务半径，超出范围则跳过
                if (fw.getServiceRadius() != null && fw.getServiceRadius() > 0 && dist > fw.getServiceRadius()) {
                    log.debug("前置仓{}超出服务半径({}km > {}km), 跳过", fw.getWarehouseCode(), dist, fw.getServiceRadius());
                    continue;
                }
                if (checkWarehouseStock(fw.getId(), request.getProductCodes())) {
                    BigDecimal freight = calculateFreight(dist, request.getTotalWeight());
                    // 前置仓给得分加成（*0.7 降低得分，更容易被选中）
                    double score = (dist * 0.6 + freight.doubleValue() * 0.4) * 0.7;
                    OrderRoutingResult.WarehouseCandidate c = new OrderRoutingResult.WarehouseCandidate();
                    c.setWarehouseId(fw.getId());
                    c.setWarehouseName(fw.getWarehouseName());
                    c.setDistance(dist);
                    c.setFreight(freight);
                    c.setScore(score);
                    c.setHasStock(true);
                    candidates.add(c);
                    log.debug("前置仓{}加入候选, dist={}km, score={}", fw.getWarehouseCode(), dist, score);
                }
            }

            log.info("路由引擎: 前置仓通过候选数={}", candidates.size());

            // 若前置仓候选不足，补充物理仓（兜底）
            List<Warehouse> physicalWarehouses = allWarehouses.stream()
                    .filter(w -> !"VIRTUAL".equals(w.getWarehouseCategory())
                            && !"FORWARD".equals(w.getWarehouseCategory()))
                    .collect(Collectors.toList());

            log.info("路由引擎: 物理仓候选数={}", physicalWarehouses.size());

            for (Warehouse pw : physicalWarehouses) {
                if (checkWarehouseStock(pw.getId(), request.getProductCodes())) {
                    double dist = calcDistance(pw, request);
                    BigDecimal freight = calculateFreight(dist, request.getTotalWeight());
                    double score = dist * 0.6 + freight.doubleValue() * 0.4;
                    OrderRoutingResult.WarehouseCandidate c = new OrderRoutingResult.WarehouseCandidate();
                    c.setWarehouseId(pw.getId());
                    c.setWarehouseName(pw.getWarehouseName());
                    c.setDistance(dist);
                    c.setFreight(freight);
                    c.setScore(score);
                    c.setHasStock(true);
                    candidates.add(c);
                    log.debug("物理仓{}加入候选, dist={}km, score={}", pw.getWarehouseCode(), dist, score);
                }
            }

            log.info("路由引擎: 最终候选总数={}", candidates.size());

            if (candidates.isEmpty()) {
                log.warn("路由引擎: candidates为空! allWarehouses={}, forwardWH={}, physicalWH={}",
                        allWarehouses.size(),
                        allWarehouses.stream().filter(w -> "FORWARD".equals(w.getWarehouseCategory())).count(),
                        allWarehouses.stream().filter(w -> !"VIRTUAL".equals(w.getWarehouseCategory()) && !"FORWARD".equals(w.getWarehouseCategory())).count());
                result.setErrorMessage("No stock in all warehouses");
                return result;
            }

            // 按得分升序，取最优
            candidates.sort(Comparator.comparing(OrderRoutingResult.WarehouseCandidate::getScore));
            OrderRoutingResult.WarehouseCandidate best = candidates.get(0);

            log.info("路由引擎: 最优候选仓库={}, warehouseId={}, dist={}km, score={}",
                    best.getWarehouseName(), best.getWarehouseId(), best.getDistance(), best.getScore());

            // 从候选列表或allWarehouses中取完整仓库信息（避免getById失败）
            Warehouse selected = allWarehouses.stream()
                    .filter(w -> w.getId() != null && w.getId().equals(best.getWarehouseId()))
                    .findFirst()
                    .orElse(null);
            if (selected == null) {
                selected = warehouseService.getById(best.getWarehouseId());
            }
            if (selected == null) {
                log.error("路由引擎: 无法获取最优仓库详情, warehouseId={}", best.getWarehouseId());
                result.setErrorMessage("No stock in all warehouses (warehouse detail not found)");
                return result;
            }

            String category = selected.getWarehouseCategory() == null ? "PHYSICAL" : selected.getWarehouseCategory();
            String reason = String.format("%s route: dist=%.2fkm, freight=%.2f, score=%.2f",
                    "FORWARD".equals(category) ? "ForwardWarehouse" : "PhysicalWarehouse",
                    best.getDistance(), best.getFreight() != null ? best.getFreight().doubleValue() : 0.0, best.getScore());

            result.setSuccess(true);
            result.setWarehouseId(best.getWarehouseId());
            result.setWarehouseName(best.getWarehouseName());
            result.setWarehouseCode(selected.getWarehouseCode());
            result.setLegalEntityId(selected.getLegalEntityId());
            result.setEstimatedDistance(best.getDistance());
            result.setEstimatedFreight(best.getFreight());
            result.setRoutingScore(best.getScore());
            result.setRoutingReason(reason);
            result.setAlternatives(candidates.subList(0, Math.min(3, candidates.size())));

            log.info("订单路由成功(PhaseE): 仓库={}, 类型={}, 距离={}km, 得分={}",
                    best.getWarehouseName(), category, best.getDistance(), best.getScore());

        } catch (Exception e) {
            log.error("订单路由失败", e);
            result.setErrorMessage("订单路由失败: " + e.getMessage());
        }

        return result;
    }

    /**
     * 构建虚拟仓路由结果
     */
    private OrderRoutingResult buildRoutingResult(Warehouse warehouse, double distance,
                                                    BigDecimal freight, String reason) {
        OrderRoutingResult r = new OrderRoutingResult();
        r.setSuccess(true);
        r.setWarehouseId(warehouse.getId());
        r.setWarehouseCode(warehouse.getWarehouseCode());
        r.setWarehouseName(warehouse.getWarehouseName());
        r.setLegalEntityId(warehouse.getLegalEntityId());
        r.setEstimatedDistance(distance);
        r.setEstimatedFreight(freight);
        r.setRoutingScore(0.0);
        r.setRoutingReason(reason);
        r.setAlternatives(Collections.emptyList());
        log.info("虚拟仓路由成功: {}", reason);
        return r;
    }

    /**
     * 计算仓库到收货地址的精确距离（Haversine）
     * 若仓库或收货方经纬度缺失，降级为地址字符串匹配
     */
    private double calcDistance(Warehouse warehouse, OrderRoutingRequest request) {
        if (warehouse.getLatitude() != null && warehouse.getLongitude() != null
                && request.getReceiverLatitude() != null && request.getReceiverLongitude() != null) {
            double dist = HaversineUtil.distance(
                    warehouse.getLatitude(), warehouse.getLongitude(),
                    BigDecimal.valueOf(request.getReceiverLatitude()),
                    BigDecimal.valueOf(request.getReceiverLongitude())
            );
            log.debug("Haversine距离: 仓库={}, 距离={}km", warehouse.getWarehouseCode(), dist);
            return dist;
        }
        // 降级：地址字符串匹配
        return calculateSimpleDistance(warehouse.getAddress(),
                request.getReceiverProvince(), request.getReceiverCity(), request.getReceiverDistrict());
    }
    
    /**
     * 路由OMS订单
     */
    @Override
    public OrderRoutingResult routeOrder(Long omsOrderId) {
        // 查询订单
        OmsOrder order = omsOrderService.getById(omsOrderId);
        if (order == null) {
            OrderRoutingResult result = new OrderRoutingResult();
            result.setSuccess(false);
            result.setErrorMessage("订单不存在: " + omsOrderId);
            return result;
        }
        
        // 查询订单明细
        LambdaQueryWrapper<OmsOrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsOrderItem::getOmsOrderId, omsOrderId);
        List<OmsOrderItem> items = orderItemMapper.selectList(wrapper);
        
        // 构建路由请求
        OrderRoutingRequest request = new OrderRoutingRequest();
        request.setOmsOrderId(omsOrderId);
        request.setReceiverProvince(order.getReceiverProvince());
        request.setReceiverCity(order.getReceiverCity());
        request.setReceiverDistrict(order.getReceiverDistrict());

        // Phase E: 传入经纬度（若OmsOrder存储了经纬度，直接使用Haversine精确路由；否则降级为地址匹配）
        if (order.getReceiverLat() != null && order.getReceiverLng() != null) {
            request.setReceiverLatitude(order.getReceiverLat().doubleValue());
            request.setReceiverLongitude(order.getReceiverLng().doubleValue());
        }
        
        // 提取商品编码
        List<String> productCodes = items.stream()
                .map(OmsOrderItem::getProductCode)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        request.setProductCodes(productCodes);
        
        // 估算重量 (假设每件商品1kg)
        request.setTotalWeight(items.stream()
                .mapToDouble(item -> item.getQuantity() != null ? item.getQuantity() : 1.0)
                .sum());
        
        // 执行路由
        return routeOrder(request);
    }
    
    /**
     * 应用路由结果到订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean applyRoutingResult(Long omsOrderId, OrderRoutingResult result) {
        if (!result.getSuccess()) {
            log.warn("路由结果失败，不应用到订单");
            return false;
        }
        
        OmsOrder order = new OmsOrder();
        order.setId(omsOrderId);
        order.setRoutedWarehouseId(result.getWarehouseId());
        order.setRoutedLegalEntityId(result.getLegalEntityId());
        order.setRoutingReason(result.getRoutingReason());
        order.setRoutingTime(LocalDateTime.now());
        order.setOrderStatus(2); // 更新为"已路由"状态
        order.setUpdateTime(LocalDateTime.now());
        
        boolean success = omsOrderService.updateById(order);
        
        if (success) {
            log.info("路由结果应用成功, omsOrderId: {}, warehouseId: {}", 
                    omsOrderId, result.getWarehouseId());
        }
        
        return success;
    }
    
    /**
     * 检查仓库库存（已优化：真实库存查询）
     * 
     * @param warehouseId 仓库ID
     * @param productCodes 商品编码列表
     * @return true-库存充足，false-库存不足
     */
    private boolean checkWarehouseStock(Long warehouseId, List<String> productCodes) {
        if (productCodes == null || productCodes.isEmpty()) {
            return true;
        }
        
        try {
            // 遍历所有商品，检查每个商品的库存
            for (String productCode : productCodes) {
                // 1. 根据商品编码查询商品ID
                LambdaQueryWrapper<Product> productWrapper = new LambdaQueryWrapper<>();
                productWrapper.eq(Product::getProductCode, productCode)
                              .eq(Product::getStatus, 1); // 只查询启用状态的商品
                Product product = productMapper.selectOne(productWrapper);
                
                if (product == null) {
                    log.warn("商品不存在或已停用, productCode: {}", productCode);
                    return false;
                }
                
                // 2. 查询该仓库该商品的库存
                LambdaQueryWrapper<Stock> stockWrapper = new LambdaQueryWrapper<>();
                stockWrapper.eq(Stock::getWarehouseId, warehouseId)
                           .eq(Stock::getProductId, product.getId());
                Stock stock = stockMapper.selectOne(stockWrapper);
                
                // 3. 判断库存是否充足
                if (stock == null || stock.getAvailableQuantity() == null || stock.getAvailableQuantity() <= 0) {
                    log.debug("仓库库存不足, warehouseId: {}, productCode: {}, productId: {}, availableStock: {}", 
                            warehouseId, productCode, product.getId(), 
                            stock != null ? stock.getAvailableQuantity() : 0);
                    return false;
                }
                
                log.debug("仓库库存检查通过, warehouseId: {}, productCode: {}, availableStock: {}", 
                        warehouseId, productCode, stock.getAvailableQuantity());
            }
            
            // 所有商品库存都充足
            return true;
            
        } catch (Exception e) {
            log.error("检查仓库库存异常, warehouseId: {}", warehouseId, e);
            // 发生异常时，谨慎处理，返回false
            return false;
        }
    }
    
    /**
     * 计算简化距离（基于地址字符串匹配）
     */
    private double calculateSimpleDistance(String warehouseAddress, String province, String city, String district) {
        if (warehouseAddress == null) {
            return 1000.0; // 未知距离，默认1000km
        }
        // null-safe: 省/市/区任意字段为null时跳过匹配
        boolean matchCity   = city     != null && warehouseAddress.contains(city);
        boolean matchProv   = province != null && warehouseAddress.contains(province);
        boolean matchDist   = district != null && warehouseAddress.contains(district);

        if (matchProv && matchCity) {
            return matchDist ? 10.0 : 30.0;
        }
        if (matchProv) {
            return 150.0;
        }
        if (matchCity) {
            return 50.0; // 只匹配到城市（无省信息）
        }
        return 800.0; // 跨省
    }
    
    /**
     * 计算距离 (简化版：基于省市区匹配)
     * 实际应用可以集成高德/百度地图API获取精确距离
     */
    private double calculateDistance(String fromProvince, String fromCity, String fromDistrict,
                                      String toProvince, String toCity, String toDistrict) {
        // 同省同市同区
        if (Objects.equals(fromProvince, toProvince) && 
            Objects.equals(fromCity, toCity) && 
            Objects.equals(fromDistrict, toDistrict)) {
            return 10.0; // 10公里
        }
        
        // 同省同市
        if (Objects.equals(fromProvince, toProvince) && 
            Objects.equals(fromCity, toCity)) {
            return 30.0; // 30公里
        }
        
        // 同省
        if (Objects.equals(fromProvince, toProvince)) {
            return 150.0; // 150公里
        }
        
        // 邻省 (简化判断)
        if (isNeighborProvince(fromProvince, toProvince)) {
            return 500.0; // 500公里
        }
        
        // 跨省
        return 1500.0; // 1500公里
    }
    
    /**
     * 判断是否邻省 (简化版)
     */
    private boolean isNeighborProvince(String province1, String province2) {
        // TODO: 实现省份邻近关系判断
        // 这里可以维护一个省份邻近关系表
        return false;
    }
    
    /**
     * 计算运费 (简化版)
     * 实际应用应该对接快递公司API
     */
    private BigDecimal calculateFreight(double distance, Double weight) {
        if (weight == null) {
            weight = 1.0;
        }
        
        // 基础运费：首重1kg=10元
        BigDecimal baseFreight = new BigDecimal("10.00");
        
        // 续重：每增加1kg增加5元
        if (weight > 1) {
            BigDecimal additionalFreight = new BigDecimal(String.valueOf((weight - 1) * 5));
            baseFreight = baseFreight.add(additionalFreight);
        }
        
        // 距离系数
        BigDecimal distanceCoefficient;
        if (distance < 100) {
            distanceCoefficient = new BigDecimal("1.0");
        } else if (distance < 500) {
            distanceCoefficient = new BigDecimal("1.5");
        } else if (distance < 1000) {
            distanceCoefficient = new BigDecimal("2.0");
        } else {
            distanceCoefficient = new BigDecimal("3.0");
        }
        
        return baseFreight.multiply(distanceCoefficient).setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * 多仓拆单路由（智能拆单）
     * 当单个仓库库存不足时，自动拆分到多个仓库
     */
    @Override
    public MultiWarehouseRoutingResult routeOrderWithSplit(Long omsOrderId) {
        log.info("开始多仓拆单路由, omsOrderId: {}", omsOrderId);
        
        MultiWarehouseRoutingResult result = new MultiWarehouseRoutingResult();
        result.setSuccess(false);
        result.setNeedSplit(false);
        
        try {
            // 1. 查询订单和订单明细
            OmsOrder order = omsOrderService.getById(omsOrderId);
            if (order == null) {
                result.setErrorMessage("订单不存在");
                return result;
            }
            
            LambdaQueryWrapper<OmsOrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(OmsOrderItem::getOmsOrderId, omsOrderId);
            List<OmsOrderItem> items = orderItemMapper.selectList(itemWrapper);
            
            if (items.isEmpty()) {
                result.setErrorMessage("订单明细为空");
                return result;
            }
            
            // 2. 构建商品需求Map: productCode -> 需求数量
            Map<String, Integer> productDemand = new HashMap<>();
            Map<String, Product> productMap = new HashMap<>();
            
            for (OmsOrderItem item : items) {
                String productCode = item.getProductCode();
                Integer quantity = item.getQuantity() != null ? item.getQuantity() : 0;
                productDemand.put(productCode, quantity);
                
                // 查询商品信息
                LambdaQueryWrapper<Product> productWrapper = new LambdaQueryWrapper<>();
                productWrapper.eq(Product::getProductCode, productCode);
                Product product = productMapper.selectOne(productWrapper);
                if (product != null) {
                    productMap.put(productCode, product);
                }
            }
            
            // 3. 查询所有仓库
            List<Warehouse> warehouses = warehouseService.list();
            if (warehouses.isEmpty()) {
                result.setErrorMessage("系统中没有可用的仓库");
                return result;
            }
            
            // 4. 查询各仓库库存情况
            Map<Long, Map<String, Integer>> warehouseStockMap = new HashMap<>();
            for (Warehouse warehouse : warehouses) {
                Map<String, Integer> stockMap = new HashMap<>();
                
                for (String productCode : productDemand.keySet()) {
                    Product product = productMap.get(productCode);
                    if (product != null) {
                        LambdaQueryWrapper<Stock> stockWrapper = new LambdaQueryWrapper<>();
                        stockWrapper.eq(Stock::getWarehouseId, warehouse.getId())
                                   .eq(Stock::getProductId, product.getId());
                        Stock stock = stockMapper.selectOne(stockWrapper);
                        
                        int availableQty = (stock != null && stock.getAvailableQuantity() != null) 
                                ? stock.getAvailableQuantity() : 0;
                        stockMap.put(productCode, availableQty);
                    }
                }
                
                warehouseStockMap.put(warehouse.getId(), stockMap);
            }
            
            // 5. 尝试单仓满足
            for (Warehouse warehouse : warehouses) {
                boolean canFullfill = true;
                Map<String, Integer> stockMap = warehouseStockMap.get(warehouse.getId());
                
                for (Map.Entry<String, Integer> entry : productDemand.entrySet()) {
                    String productCode = entry.getKey();
                    Integer requiredQty = entry.getValue();
                    Integer availableQty = stockMap.getOrDefault(productCode, 0);
                    
                    if (availableQty < requiredQty) {
                        canFullfill = false;
                        break;
                    }
                }
                
                if (canFullfill) {
                    // 单仓可以满足，不需要拆单
                    result.setNeedSplit(false);
                    result.setSuccess(true);
                    result.setSplitCount(1);
                    
                    MultiWarehouseRoutingResult.SplitOrderDetail detail = createSplitDetail(
                            1, warehouse, productDemand, productMap, stockMap, order);
                    
                    result.setSplitOrders(Collections.singletonList(detail));
                    result.setTotalFreight(detail.getEstimatedFreight());
                    
                    log.info("单仓可满足订单, warehouseId: {}, warehouseName: {}", 
                            warehouse.getId(), warehouse.getWarehouseName());
                    return result;
                }
            }
            
            // 6. 执行智能拆单逻辑
            List<MultiWarehouseRoutingResult.SplitOrderDetail> splitOrders = performSmartSplit(
                    warehouses, productDemand, productMap, warehouseStockMap, order);
            
            if (splitOrders.isEmpty()) {
                result.setErrorMessage("所有仓库总库存不足，无法完成订单");
                return result;
            }
            
            // 7. 计算总运费
            BigDecimal totalFreight = splitOrders.stream()
                    .map(MultiWarehouseRoutingResult.SplitOrderDetail::getEstimatedFreight)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            result.setNeedSplit(true);
            result.setSuccess(true);
            result.setSplitCount(splitOrders.size());
            result.setSplitOrders(splitOrders);
            result.setTotalFreight(totalFreight);
            
            log.info("多仓拆单完成, 拆分为{}个子订单, 总运费: {}", splitOrders.size(), totalFreight);
            return result;
            
        } catch (Exception e) {
            log.error("多仓拆单路由失败", e);
            result.setErrorMessage("多仓拆单路由失败: " + e.getMessage());
            return result;
        }
    }
    
    /**
     * 执行智能拆单逻辑
     */
    private List<MultiWarehouseRoutingResult.SplitOrderDetail> performSmartSplit(
            List<Warehouse> warehouses, 
            Map<String, Integer> productDemand,
            Map<String, Product> productMap,
            Map<Long, Map<String, Integer>> warehouseStockMap,
            OmsOrder order) {
        
        List<MultiWarehouseRoutingResult.SplitOrderDetail> splitOrders = new ArrayList<>();
        Map<String, Integer> remainingDemand = new HashMap<>(productDemand);
        
        // 按距离排序仓库：前置仓优先（FORWARD先排），物理仓兜底
        List<Warehouse> sortedWarehouses = warehouses.stream()
                .sorted(Comparator
                        // 前置仓排在前面
                        .comparingInt((Warehouse w) -> "FORWARD".equals(w.getWarehouseCategory()) ? 0 : 1)
                        // 同类型内按Haversine距离排序（Phase E）
                        .thenComparingDouble(w -> {
                            OrderRoutingRequest dummy = new OrderRoutingRequest();
                            dummy.setReceiverProvince(order.getReceiverProvince());
                            dummy.setReceiverCity(order.getReceiverCity());
                            dummy.setReceiverDistrict(order.getReceiverDistrict());
                            // Phase E: 传入经纬度使Haversine精确计算生效
                            if (order.getReceiverLat() != null && order.getReceiverLng() != null) {
                                dummy.setReceiverLatitude(order.getReceiverLat().doubleValue());
                                dummy.setReceiverLongitude(order.getReceiverLng().doubleValue());
                            }
                            return calcDistance(w, dummy);
                        }))
                .collect(Collectors.toList());
        
        int orderIndex = 1;
        
        // 贪心算法：优先从最近的仓库分配
        for (Warehouse warehouse : sortedWarehouses) {
            Map<String, Integer> stockMap = warehouseStockMap.get(warehouse.getId());
            Map<String, Integer> allocated = new HashMap<>();
            
            boolean hasAllocation = false;
            
            // 为每个商品分配库存
            for (Map.Entry<String, Integer> entry : remainingDemand.entrySet()) {
                String productCode = entry.getKey();
                Integer required = entry.getValue();
                
                if (required <= 0) continue;
                
                Integer available = stockMap.getOrDefault(productCode, 0);
                if (available > 0) {
                    int allocate = Math.min(required, available);
                    allocated.put(productCode, allocate);
                    remainingDemand.put(productCode, required - allocate);
                    hasAllocation = true;
                }
            }
            
            // 如果该仓库有分配，创建子订单
            if (hasAllocation) {
                MultiWarehouseRoutingResult.SplitOrderDetail detail = createSplitDetail(
                        orderIndex++, warehouse, allocated, productMap, stockMap, order);
                splitOrders.add(detail);
            }
            
            // 检查是否所有需求都已满足
            boolean allSatisfied = remainingDemand.values().stream()
                    .allMatch(qty -> qty <= 0);
            
            if (allSatisfied) {
                break;
            }
        }
        
        // 检查是否还有未满足的需求
        boolean hasUnmet = remainingDemand.values().stream()
                .anyMatch(qty -> qty > 0);
        
        if (hasUnmet) {
            log.warn("部分商品库存不足，无法完全满足订单: {}", remainingDemand);
            return new ArrayList<>(); // 返回空列表表示失败
        }
        
        return splitOrders;
    }
    
    /**
     * 创建拆单明细
     */
    private MultiWarehouseRoutingResult.SplitOrderDetail createSplitDetail(
            int orderIndex,
            Warehouse warehouse,
            Map<String, Integer> allocatedProducts,
            Map<String, Product> productMap,
            Map<String, Integer> stockMap,
            OmsOrder order) {
        
        MultiWarehouseRoutingResult.SplitOrderDetail detail = new MultiWarehouseRoutingResult.SplitOrderDetail();
        detail.setOrderIndex(orderIndex);
        detail.setWarehouseId(warehouse.getId());
        detail.setWarehouseCode(warehouse.getWarehouseCode());
        detail.setWarehouseName(warehouse.getWarehouseName());
        detail.setLegalEntityId(warehouse.getLegalEntityId());
        
        // 计算距离（Haversine精确距离）
        OrderRoutingRequest dummy = new OrderRoutingRequest();
        dummy.setReceiverProvince(order.getReceiverProvince());
        dummy.setReceiverCity(order.getReceiverCity());
        dummy.setReceiverDistrict(order.getReceiverDistrict());
        // Phase E: 若OmsOrder有经纬度，传入Haversine精确计算
        if (order.getReceiverLat() != null && order.getReceiverLng() != null) {
            dummy.setReceiverLatitude(order.getReceiverLat().doubleValue());
            dummy.setReceiverLongitude(order.getReceiverLng().doubleValue());
        }
        double distance = calcDistance(warehouse, dummy);
        detail.setEstimatedDistance(distance);
        
        // 计算重量（假设每件商品1kg）
        double totalWeight = allocatedProducts.values().stream()
                .mapToInt(Integer::intValue)
                .sum();
        
        // 计算运费
        BigDecimal freight = calculateFreight(distance, totalWeight);
        detail.setEstimatedFreight(freight);
        
        // 计算得分
        double score = distance * 0.6 + freight.doubleValue() * 0.4;
        detail.setRoutingScore(score);
        
        // 构建商品明细
        List<MultiWarehouseRoutingResult.ProductItem> productItems = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : allocatedProducts.entrySet()) {
            String productCode = entry.getKey();
            Integer allocatedQty = entry.getValue();
            
            MultiWarehouseRoutingResult.ProductItem item = new MultiWarehouseRoutingResult.ProductItem();
            Product product = productMap.get(productCode);
            if (product != null) {
                item.setProductId(product.getId());
                item.setProductCode(product.getProductCode());
                item.setProductName(product.getProductName());
            }
            item.setRequiredQuantity(allocatedQty);
            item.setAllocatedQuantity(allocatedQty);
            item.setAvailableStock(stockMap.getOrDefault(productCode, 0));
            
            productItems.add(item);
        }
        detail.setProducts(productItems);
        
        // 设置路由原因
        detail.setRoutingReason(String.format(
                "拆单%d: 距离%.2fkm, 运费%.2f元, 商品%d种, 总数%d件",
                orderIndex, distance, freight, productItems.size(), (int)totalWeight));
        
        return detail;
    }
    
    /**
     * 应用多仓拆单路由结果
     * 说明：将原订单拆分为多个子订单，每个子订单路由到不同仓库
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean applyMultiWarehouseRouting(Long omsOrderId, MultiWarehouseRoutingResult result) {
        if (!result.getSuccess()) {
            log.warn("多仓拆单路由失败，不应用到订单");
            return false;
        }
        
        try {
            OmsOrder originalOrder = omsOrderService.getById(omsOrderId);
            if (originalOrder == null) {
                log.error("原始订单不存在: {}", omsOrderId);
                return false;
            }
            
            if (!result.getNeedSplit()) {
                // 不需要拆单，直接更新原订单
                MultiWarehouseRoutingResult.SplitOrderDetail detail = result.getSplitOrders().get(0);
                originalOrder.setRoutedWarehouseId(detail.getWarehouseId());
                originalOrder.setRoutedLegalEntityId(detail.getLegalEntityId());
                originalOrder.setRoutingReason(detail.getRoutingReason());
                originalOrder.setRoutingTime(LocalDateTime.now());
                originalOrder.setOrderStatus(2); // 已路由
                originalOrder.setUpdateTime(LocalDateTime.now());
                
                return omsOrderService.updateById(originalOrder);
            }
            
            // 需要拆单
            log.info("开始拆分订单, 原订单: {}, 拆分数: {}", omsOrderId, result.getSplitCount());
            
            // 查询原订单明细
            LambdaQueryWrapper<OmsOrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(OmsOrderItem::getOmsOrderId, omsOrderId);
            List<OmsOrderItem> originalItems = orderItemMapper.selectList(itemWrapper);
            Map<String, OmsOrderItem> itemMap = originalItems.stream()
                    .collect(Collectors.toMap(OmsOrderItem::getProductCode, i -> i));
            
            List<Long> subOrderIds = new ArrayList<>();
            
            // 为每个拆单明细创建子订单
            for (MultiWarehouseRoutingResult.SplitOrderDetail detail : result.getSplitOrders()) {
                OmsOrder subOrder = new OmsOrder();
                
                // 复制原订单信息
                subOrder.setOmsOrderNo(originalOrder.getOmsOrderNo() + "-" + detail.getOrderIndex());
                subOrder.setPlatformType(originalOrder.getPlatformType());
                subOrder.setPlatformOrderNo(originalOrder.getPlatformOrderNo());
                subOrder.setBuyerId(originalOrder.getBuyerId());
                subOrder.setBuyerNick(originalOrder.getBuyerNick());
                subOrder.setReceiverName(originalOrder.getReceiverName());
                subOrder.setReceiverPhone(originalOrder.getReceiverPhone());
                subOrder.setReceiverProvince(originalOrder.getReceiverProvince());
                subOrder.setReceiverCity(originalOrder.getReceiverCity());
                subOrder.setReceiverDistrict(originalOrder.getReceiverDistrict());
                subOrder.setReceiverAddress(originalOrder.getReceiverAddress());
                
                // 设置路由信息
                subOrder.setRoutedWarehouseId(detail.getWarehouseId());
                subOrder.setRoutedLegalEntityId(detail.getLegalEntityId());
                subOrder.setRoutingReason(detail.getRoutingReason());
                subOrder.setRoutingTime(LocalDateTime.now());
                subOrder.setOrderStatus(2); // 已路由
                
                // 计算子订单金额
                BigDecimal subOrderAmount = BigDecimal.ZERO;
                for (MultiWarehouseRoutingResult.ProductItem product : detail.getProducts()) {
                    OmsOrderItem originalItem = itemMap.get(product.getProductCode());
                    if (originalItem != null && originalItem.getPrice() != null) {
                        BigDecimal itemAmount = originalItem.getPrice()
                                .multiply(BigDecimal.valueOf(product.getAllocatedQuantity()));
                        subOrderAmount = subOrderAmount.add(itemAmount);
                    }
                }
                subOrder.setTotalAmount(subOrderAmount);
                subOrder.setFreight(detail.getEstimatedFreight());
                
                subOrder.setParentOrderId(omsOrderId); // 标记父订单
                subOrder.setCreateTime(LocalDateTime.now());
                subOrder.setUpdateTime(LocalDateTime.now());
                
                // 保存子订单
                omsOrderService.save(subOrder);
                subOrderIds.add(subOrder.getId());
                
                // 创建子订单明细
                for (MultiWarehouseRoutingResult.ProductItem product : detail.getProducts()) {
                    OmsOrderItem originalItem = itemMap.get(product.getProductCode());
                    if (originalItem != null) {
                        OmsOrderItem subItem = new OmsOrderItem();
                        subItem.setOmsOrderId(subOrder.getId());
                        subItem.setProductId(product.getProductId());
                        subItem.setProductCode(product.getProductCode());
                        subItem.setProductName(product.getProductName());
                        subItem.setQuantity(product.getAllocatedQuantity());
                        subItem.setPrice(originalItem.getPrice());
                        subItem.setTotalAmount(originalItem.getPrice()
                                .multiply(BigDecimal.valueOf(product.getAllocatedQuantity())));
                        subItem.setCreateTime(LocalDateTime.now());
                        
                        orderItemMapper.insert(subItem);
                    }
                }
                
                log.info("创建子订单成功: 订单号={}, 仓库={}, 商品数={}",
                        subOrder.getOmsOrderNo(), detail.getWarehouseName(), detail.getProducts().size());
            }
            
            // 更新原订单状态为"已拆单"
            originalOrder.setOrderStatus(11); // 11-已拆单（新增状态）
            originalOrder.setRoutingReason(String.format("订单已拆分为%d个子订单", result.getSplitCount()));
            originalOrder.setRoutingTime(LocalDateTime.now());
            originalOrder.setUpdateTime(LocalDateTime.now());
            originalOrder.setRemark(originalOrder.getRemark() != null ? 
                    originalOrder.getRemark() + "; 子订单ID: " + subOrderIds : 
                    "子订单ID: " + subOrderIds);
            
            omsOrderService.updateById(originalOrder);
            
            log.info("多仓拆单应用成功, 原订单: {}, 子订单数: {}", omsOrderId, subOrderIds.size());
            return true;
            
        } catch (Exception e) {
            log.error("应用多仓拆单路由失败", e);
            throw e;
        }
    }
}
