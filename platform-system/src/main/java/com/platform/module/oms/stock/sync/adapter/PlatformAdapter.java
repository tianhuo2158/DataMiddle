package com.platform.module.oms.stock.sync.adapter;

import com.platform.module.oms.stock.sync.dto.PlatformStockStatus;
import com.platform.module.oms.stock.sync.dto.StockSyncResult;

import java.util.List;

/**
 * 平台适配器接口
 * 定义各电商平台的库存同步操作规范
 */
public interface PlatformAdapter {
    
    /**
     * 获取平台名称
     * @return 平台标识（youzan/wdt/pdd）
     */
    String getPlatformName();
    
    /**
     * 推送库存到平台
     * @param sku SKU编码
     * @param quantity 库存数量
     * @param warehouseId 仓库ID
     * @return 同步结果
     */
    StockSyncResult pushStock(String sku, Integer quantity, Long warehouseId);
    
    /**
     * 批量推送库存
     * @param stockList 库存列表
     * @return 同步结果列表
     */
    List<StockSyncResult> batchPushStock(List<StockPushRequest> stockList);
    
    /**
     * 从平台拉取库存
     * @param sku SKU编码
     * @return 平台库存状态
     */
    PlatformStockStatus pullStock(String sku);
    
    /**
     * 批量拉取库存
     * @param skuList SKU列表
     * @return 平台库存状态列表
     */
    List<PlatformStockStatus> batchPullStock(List<String> skuList);
    
    /**
     * 测试平台连接
     * @return 是否连接成功
     */
    boolean testConnection();
    
    /**
     * 库存推送请求
     */
    class StockPushRequest {
        private String sku;
        private Integer quantity;
        private Long warehouseId;
        
        public StockPushRequest(String sku, Integer quantity, Long warehouseId) {
            this.sku = sku;
            this.quantity = quantity;
            this.warehouseId = warehouseId;
        }
        
        public String getSku() {
            return sku;
        }
        
        public void setSku(String sku) {
            this.sku = sku;
        }
        
        public Integer getQuantity() {
            return quantity;
        }
        
        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
        
        public Long getWarehouseId() {
            return warehouseId;
        }
        
        public void setWarehouseId(Long warehouseId) {
            this.warehouseId = warehouseId;
        }
    }
}
