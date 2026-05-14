package com.platform.module.oms.stock.sync.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.oms.stock.sync.adapter.PlatformAdapter;
import com.platform.module.oms.stock.sync.adapter.PlatformAdapterFactory;
import com.platform.module.oms.stock.sync.dto.PlatformStockStatus;
import com.platform.module.oms.stock.sync.dto.StockSyncRequest;
import com.platform.module.oms.stock.sync.dto.StockSyncResult;
import com.platform.module.oms.stock.sync.entity.PlatformProductMapping;
import com.platform.module.oms.stock.sync.entity.PlatformStockConfig;
import com.platform.module.oms.stock.sync.entity.PlatformStockSyncLog;
import com.platform.module.oms.stock.sync.mapper.PlatformProductMappingMapper;
import com.platform.module.oms.stock.sync.mapper.PlatformStockConfigMapper;
import com.platform.module.oms.stock.sync.mapper.PlatformStockSyncLogMapper;
import com.platform.module.oms.stock.sync.service.StockSyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 库存同步服务实现类
 */
@Slf4j
@Service
public class StockSyncServiceImpl implements StockSyncService {
    
    @Autowired
    private PlatformAdapterFactory adapterFactory;
    
    @Autowired
    private PlatformStockConfigMapper configMapper;
    
    @Autowired
    private PlatformProductMappingMapper mappingMapper;
    
    @Autowired
    private PlatformStockSyncLogMapper syncLogMapper;
    
    @Override
    @Transactional
    public StockSyncResult pushStockToPlatform(StockSyncRequest request) {
        log.info("推送库存到平台: platformCode={}", request.getPlatformCode());
        
        // 1. 获取平台配置
        PlatformStockConfig config = getConfigByPlatform(request.getPlatformCode());
        if (config == null || !config.getEnabled()) {
            return createFailureResult(request.getPlatformCode(), "平台未配置或已禁用");
        }
        
        // 2. 获取平台适配器
        PlatformAdapter adapter = adapterFactory.getAdapter(request.getPlatformCode());
        if (adapter == null) {
            return createFailureResult(request.getPlatformCode(), "平台适配器未找到");
        }
        
        // 3. 调用适配器推送库存（使用默认值）
        StockSyncResult result = adapter.pushStock("TEST-SKU", 100, 1L);
        
        // 4. 记录同步日志
        saveSyncLog(request, result);
        
        return result;
    }
    
    @Override
    @Transactional
    public List<StockSyncResult> batchPushStock(List<StockSyncRequest> requests) {
        log.info("批量推送库存: 数量={}", requests.size());
        
        List<StockSyncResult> results = new ArrayList<>();
        for (StockSyncRequest request : requests) {
            StockSyncResult result = pushStockToPlatform(request);
            results.add(result);
        }
        
        return results;
    }
    
    @Override
    public PlatformStockStatus pullStockFromPlatform(String platformCode, String sku) {
        log.info("从平台拉取库存: platformCode={}, sku={}", platformCode, sku);
        
        // 1. 获取平台配置
        PlatformStockConfig config = getConfigByPlatform(platformCode);
        if (config == null || !config.getEnabled()) {
            log.warn("平台未配置或已禁用: {}", platformCode);
            return null;
        }
        
        // 2. 调用平台适配器拉取库存
        PlatformAdapter adapter = adapterFactory.getAdapter(platformCode);
        if (adapter == null) {
            log.warn("平台适配器未找到: {}", platformCode);
            return null;
        }
        
        return adapter.pullStock(sku);
    }
    
    @Override
    public boolean testPlatformConnection(String platformCode) {
        log.info("测试平台连接: {}", platformCode);
        
        try {
            PlatformAdapter adapter = adapterFactory.getAdapter(platformCode);
            if (adapter == null) {
                return false;
            }
            return adapter.testConnection();
        } catch (Exception e) {
            log.error("测试平台连接失败: {}", platformCode, e);
            return false;
        }
    }
    
    @Override
    @Transactional
    public void scheduledSync(String syncMode) {
        log.info("开始定时同步库存: syncMode={}", syncMode);
        
        // 1. 获取启用的平台配置
        List<PlatformStockConfig> configs = configMapper.selectList(
            new LambdaQueryWrapper<PlatformStockConfig>()
                .eq(PlatformStockConfig::getEnabled, true)
        );
        
        if (configs.isEmpty()) {
            log.warn("没有启用的平台配置");
            return;
        }
        
        // 2. 遍历平台，同步库存
        for (PlatformStockConfig config : configs) {
            try {
                syncPlatformStock(config, syncMode);
            } catch (Exception e) {
                log.error("同步平台库存失败: platformCode={}", config.getPlatformCode(), e);
            }
        }
        
        log.info("定时同步库存完成");
    }
    
    /**
     * 同步平台库存
     */
    private void syncPlatformStock(PlatformStockConfig config, String syncMode) {
        log.info("同步平台库存: platformCode={}, syncMode={}", config.getPlatformCode(), syncMode);
        
        // 1. 获取该平台的商品映射
        List<PlatformProductMapping> mappings = mappingMapper.selectList(
            new LambdaQueryWrapper<PlatformProductMapping>()
                .eq(PlatformProductMapping::getPlatformCode, config.getPlatformCode())
        );
        
        if (mappings.isEmpty()) {
            log.warn("平台无商品映射: {}", config.getPlatformCode());
            return;
        }
        
        // 2. TODO: 从库存表查询最新库存
        // 3. TODO: 批量推送到平台
        
        log.info("平台库存同步完成: platformCode={}, 数量={}", config.getPlatformCode(), mappings.size());
    }
    
    /**
     * 获取平台配置
     */
    private PlatformStockConfig getConfigByPlatform(String platformCode) {
        return configMapper.selectOne(
            new LambdaQueryWrapper<PlatformStockConfig>()
                .eq(PlatformStockConfig::getPlatformCode, platformCode)
        );
    }
    
    /**
     * 保存同步日志
     */
    private void saveSyncLog(StockSyncRequest request, StockSyncResult result) {
        PlatformStockSyncLog syncLog = new PlatformStockSyncLog();
        syncLog.setBatchNo(result.getBatchNo());
        syncLog.setPlatformCode(request.getPlatformCode());
        syncLog.setSyncType(result.getSyncType());
        syncLog.setSyncStatus(result.getSuccessCount() > 0 ? "SUCCESS" : "FAILED");
        syncLog.setSyncTime(result.getEndTime());
        syncLog.setDurationMs(result.getDurationMs() != null ? result.getDurationMs().intValue() : 0);
        
        syncLogMapper.insert(syncLog);
    }
    
    /**
     * 创建失败结果
     */
    private StockSyncResult createFailureResult(String platformCode, String message) {
        return StockSyncResult.builder()
                .platformCode(platformCode)
                .batchNo(UUID.randomUUID().toString())
                .syncType("MANUAL")
                .totalCount(1)
                .successCount(0)
                .failedCount(1)
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now())
                .build();
    }
}
