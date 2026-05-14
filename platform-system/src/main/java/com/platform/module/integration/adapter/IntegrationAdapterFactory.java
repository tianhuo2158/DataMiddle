package com.platform.module.integration.adapter;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.integration.entity.IntegrationConfig;
import com.platform.module.integration.mapper.IntegrationConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 集成适配器工厂（统一调度门面）
 *
 * 使用方式：
 *   // 获取当前启用的 WMS 适配器（自动从配置表读取）
 *   WmsAdapter wms = adapterFactory.getWmsAdapter();
 *   wms.pushInboundOrder(order);
 *
 *   // 切换供应商：只需在 tb_integration_config 改一行记录
 *   // 旧：provider_code=generic_http_wms → 新：provider_code=yiwei_wms
 *   // 代码层零改动
 *
 * 供应商切换规则：
 *   1. 数据库 tb_integration_config 中 status=1 的为当前启用供应商
 *   2. 同一 system_type 只能有一个 status=1 的记录
 *   3. 切换时：旧记录 status=0，新记录 status=1，重新调用 reload() 即可
 */
@Slf4j
@Component
public class IntegrationAdapterFactory {

    // Spring 自动注入所有 WmsAdapter 实现，key = Bean名称
    @Autowired
    private Map<String, WmsAdapter> wmsAdapters;

    @Autowired
    private Map<String, OmsAdapter> omsAdapters;

    @Autowired
    private Map<String, PosAdapter> posAdapters;

    @Autowired
    private Map<String, TmsAdapter> tmsAdapters;

    @Autowired
    private IntegrationConfigMapper configMapper;

    // 运行时缓存（避免每次查DB）
    private final Map<String, String> activeProviderCache = new ConcurrentHashMap<>();

    // ==================== 获取当前活跃适配器 ====================

    /**
     * 获取当前启用的 WMS 适配器
     * @throws IllegalStateException 未配置启用的WMS时抛出
     */
    public WmsAdapter getWmsAdapter() {
        String providerCode = getActiveProviderCode("WMS");
        return findAdapter(wmsAdapters, providerCode, "WMS");
    }

    /**
     * 获取当前启用的 OMS 适配器
     */
    public OmsAdapter getOmsAdapter() {
        String providerCode = getActiveProviderCode("OMS");
        return findAdapter(omsAdapters, providerCode, "OMS");
    }

    /**
     * 获取当前启用的 POS 适配器
     */
    public PosAdapter getPosAdapter() {
        String providerCode = getActiveProviderCode("POS");
        return findAdapter(posAdapters, providerCode, "POS");
    }

    /**
     * 获取当前启用的 TMS 适配器
     */
    public TmsAdapter getTmsAdapter() {
        String providerCode = getActiveProviderCode("TMS");
        return findAdapter(tmsAdapters, providerCode, "TMS");
    }

    // ==================== 按供应商编码获取（多供应商并存场景）====================

    public WmsAdapter getWmsAdapter(String providerCode) {
        return findAdapter(wmsAdapters, providerCode, "WMS");
    }

    public OmsAdapter getOmsAdapter(String providerCode) {
        return findAdapter(omsAdapters, providerCode, "OMS");
    }

    public PosAdapter getPosAdapter(String providerCode) {
        return findAdapter(posAdapters, providerCode, "POS");
    }

    public TmsAdapter getTmsAdapter(String providerCode) {
        return findAdapter(tmsAdapters, providerCode, "TMS");
    }

    // ==================== 管理方法 ====================

    /**
     * 测试指定系统的连通性
     */
    public boolean testConnection(String systemType) {
        try {
            switch (systemType.toUpperCase()) {
                case "WMS": return getWmsAdapter().testConnection();
                case "OMS": return getOmsAdapter().testConnection();
                case "POS": return getPosAdapter().testConnection();
                case "TMS": return getTmsAdapter().testConnection();
                default: return false;
            }
        } catch (Exception e) {
            log.error("[AdapterFactory] 连通性测试异常: systemType={}, error={}", systemType, e.getMessage());
            return false;
        }
    }

    /**
     * 获取所有已注册的适配器清单
     */
    public Map<String, List<String>> getAllAdapters() {
        Map<String, List<String>> all = new ConcurrentHashMap<>();
        all.put("WMS", wmsAdapters.values().stream()
                .map(WmsAdapter::getProviderCode).collect(Collectors.toList()));
        all.put("OMS", omsAdapters.values().stream()
                .map(OmsAdapter::getProviderCode).collect(Collectors.toList()));
        all.put("POS", posAdapters.values().stream()
                .map(PosAdapter::getProviderCode).collect(Collectors.toList()));
        all.put("TMS", tmsAdapters.values().stream()
                .map(TmsAdapter::getProviderCode).collect(Collectors.toList()));
        return all;
    }

    /**
     * 刷新适配器缓存（切换供应商后调用）
     * 无需重启服务，数据库改完配置后调用此方法即可热切换
     */
    public void reload() {
        activeProviderCache.clear();
        log.info("[AdapterFactory] 适配器缓存已刷新，下次调用将重新从DB读取活跃供应商");
    }

    /**
     * 获取指定系统类型当前配置信息
     */
    public IntegrationConfig getActiveConfig(String systemType) {
        return configMapper.selectOne(new LambdaQueryWrapper<IntegrationConfig>()
                .eq(IntegrationConfig::getSystemType, systemType.toUpperCase())
                .eq(IntegrationConfig::getStatus, 1)
                .eq(IntegrationConfig::getIsDeleted, 0)
                .orderByDesc(IntegrationConfig::getUpdateTime)
                .last("LIMIT 1"));
    }

    // ==================== 私有方法 ====================

    private String getActiveProviderCode(String systemType) {
        // 先查缓存
        String cached = activeProviderCache.get(systemType);
        if (cached != null) return cached;

        // 查DB
        IntegrationConfig config = getActiveConfig(systemType);
        if (config == null) {
            log.warn("[AdapterFactory] 未找到启用的{}配置，使用默认实现", systemType);
            // 返回各类型默认实现
            String defaultCode = getDefaultProviderCode(systemType);
            activeProviderCache.put(systemType, defaultCode);
            return defaultCode;
        }

        activeProviderCache.put(systemType, config.getProviderCode());
        log.info("[AdapterFactory] {}使用适配器: {}", systemType, config.getProviderCode());
        return config.getProviderCode();
    }

    private String getDefaultProviderCode(String systemType) {
        switch (systemType) {
            case "WMS": return "generic_http_wms";
            case "OMS": return "generic_http_oms";
            case "POS": return "kema_pos";       // 科脉存档，默认fallback
            case "TMS": return "kuaidinian_tms";
            default: throw new IllegalArgumentException("未知系统类型: " + systemType);
        }
    }

    @SuppressWarnings("unchecked")
    private <T> T findAdapter(Map<String, ?> adapters, String providerCode, String systemType) {
        // 先按 providerCode 精确匹配 Bean
        for (Map.Entry<String, ?> entry : adapters.entrySet()) {
            Object adapter = entry.getValue();
            String code = getAdapterCode(adapter);
            if (providerCode.equals(code)) {
                return (T) adapter;
            }
        }
        // 未找到则尝试按 Bean 名称匹配
        if (adapters.containsKey(providerCode)) {
            return (T) adapters.get(providerCode);
        }
        throw new IllegalStateException(
                "未找到 " + systemType + " 适配器: providerCode=" + providerCode
                + "，已注册: " + adapters.values().stream()
                        .map(a -> getAdapterCode(a)).collect(Collectors.joining(",")));
    }

    private String getAdapterCode(Object adapter) {
        if (adapter instanceof WmsAdapter) return ((WmsAdapter) adapter).getProviderCode();
        if (adapter instanceof OmsAdapter) return ((OmsAdapter) adapter).getProviderCode();
        if (adapter instanceof PosAdapter) return ((PosAdapter) adapter).getProviderCode();
        if (adapter instanceof TmsAdapter) return ((TmsAdapter) adapter).getProviderCode();
        return "";
    }
}
