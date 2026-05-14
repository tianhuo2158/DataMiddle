package com.platform.module.oms.stock.sync.service;

import com.platform.module.oms.stock.sync.dto.StockSyncRequest;
import com.platform.module.oms.stock.sync.dto.StockSyncResult;
import com.platform.module.oms.stock.sync.dto.PlatformStockStatus;

import java.util.List;

/**
 * 库存同步服务接口
 */
public interface StockSyncService {
    
    /**
     * 推送库存到平台
     * @param request 同步请求
     * @return 同步结果
     */
    StockSyncResult pushStockToPlatform(StockSyncRequest request);
    
    /**
     * 批量推送库存
     * @param requests 同步请求列表
     * @return 同步结果列表
     */
    List<StockSyncResult> batchPushStock(List<StockSyncRequest> requests);
    
    /**
     * 从平台拉取库存
     * @param platform 平台名称
     * @param sku SKU编码
     * @return 平台库存状态
     */
    PlatformStockStatus pullStockFromPlatform(String platform, String sku);
    
    /**
     * 测试平台连接
     * @param platform 平台名称
     * @return 是否连接成功
     */
    boolean testPlatformConnection(String platform);
    
    /**
     * 定时同步库存（全量/增量）
     * @param syncMode 同步模式（FULL/INCREMENTAL）
     */
    void scheduledSync(String syncMode);
}
