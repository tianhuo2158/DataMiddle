package com.platform.module.oms.stock.sync.adapter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 平台适配器工厂
 * 根据平台名称获取对应的适配器实例
 */
@Component
public class PlatformAdapterFactory {
    
    private final Map<String, PlatformAdapter> adapters = new HashMap<>();
    
    @Autowired
    public PlatformAdapterFactory(List<PlatformAdapter> adapterList) {
        for (PlatformAdapter adapter : adapterList) {
            adapters.put(adapter.getPlatformName(), adapter);
        }
    }
    
    /**
     * 获取平台适配器
     * @param platformName 平台名称（youzan/wdt/pdd）
     * @return 平台适配器
     */
    public PlatformAdapter getAdapter(String platformName) {
        PlatformAdapter adapter = adapters.get(platformName);
        if (adapter == null) {
            throw new IllegalArgumentException("不支持的平台: " + platformName);
        }
        return adapter;
    }
    
    /**
     * 获取所有支持的平台
     * @return 平台名称列表
     */
    public List<String> getSupportedPlatforms() {
        return List.copyOf(adapters.keySet());
    }
}
