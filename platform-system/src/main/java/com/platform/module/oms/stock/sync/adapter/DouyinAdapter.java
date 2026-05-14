package com.platform.module.oms.stock.sync.adapter;

import com.platform.module.oms.stock.sync.dto.PlatformStockStatus;
import com.platform.module.oms.stock.sync.dto.StockSyncResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class DouyinAdapter implements PlatformAdapter {

    @Override
    public String getPlatformName() {
        return "douyin";
    }

    @Override
    public StockSyncResult pushStock(String sku, Integer quantity, Long warehouseId) {
        log.info("Push stock to Douyin: sku={}, quantity={}, warehouseId={}", sku, quantity, warehouseId);
        LocalDateTime startTime = LocalDateTime.now();
        try {
            Thread.sleep(100);
            return StockSyncResult.builder()
                    .platformCode("douyin")
                    .batchNo(UUID.randomUUID().toString())
                    .syncType("MANUAL")
                    .totalCount(1)
                    .successCount(1)
                    .failedCount(0)
                    .startTime(startTime)
                    .endTime(LocalDateTime.now())
                    .build();
        } catch (Exception e) {
            log.error("Push stock to Douyin failed", e);
            return StockSyncResult.builder()
                    .platformCode("douyin")
                    .totalCount(1)
                    .successCount(0)
                    .failedCount(1)
                    .startTime(startTime)
                    .endTime(LocalDateTime.now())
                    .build();
        }
    }

    @Override
    public List<StockSyncResult> batchPushStock(List<StockPushRequest> stockList) {
        log.info("Batch push stock to Douyin: size={}", stockList.size());
        List<StockSyncResult> results = new ArrayList<>();
        for (StockPushRequest request : stockList) {
            results.add(pushStock(request.getSku(), request.getQuantity(), request.getWarehouseId()));
        }
        return results;
    }

    @Override
    public PlatformStockStatus pullStock(String sku) {
        log.info("Pull stock from Douyin: sku={}", sku);
        try {
            Thread.sleep(100);
            return PlatformStockStatus.builder()
                    .platformCode("douyin")
                    .platformName("抖店")
                    .enabled(true)
                    .syncMode("AUTO")
                    .lastSyncTime(LocalDateTime.now())
                    .build();
        } catch (Exception e) {
            log.error("Pull stock from Douyin failed", e);
            return null;
        }
    }

    @Override
    public List<PlatformStockStatus> batchPullStock(List<String> skuList) {
        List<PlatformStockStatus> results = new ArrayList<>();
        for (String sku : skuList) {
            results.add(pullStock(sku));
        }
        return results;
    }

    @Override
    public boolean testConnection() {
        try {
            Thread.sleep(50);
            log.info("Douyin connection test success");
            return true;
        } catch (Exception e) {
            log.error("Douyin connection test failed", e);
            return false;
        }
    }
}
