package com.platform.module.inventory.service;

import com.platform.module.inventory.dto.StockLockRequest;
import com.platform.module.inventory.dto.StockUnlockRequest;
import com.platform.module.inventory.entity.StockLock;
import java.math.BigDecimal;
import java.util.List;

/**
 * 库存锁定服务
 */
public interface StockLockService {
    
    /**
     * 锁定库存
     */
    String lockStock(StockLockRequest request);
    
    /**
     * 释放库存
     */
    void unlockStock(StockUnlockRequest request);
    
    /**
     * 消耗锁定库存
     */
    void consumeStock(StockUnlockRequest request);
    
    /**
     * 查询库存锁定列表
     */
    List<StockLock> listStockLocks(Long warehouseId, Long productId, Long legalEntityId);
    
    /**
     * 按订单号查询锁定记录
     */
    StockLock getByOrderNo(String orderNo);
    
    /**
     * 自动释放过期锁定
     */
    int autoUnlockExpired();
    
    /**
     * 查询商品锁定数量
     */
    BigDecimal getLockedQty(Long productId, Long warehouseId, Long legalEntityId);
    
    /**
     * 按单据查询锁定记录
     */
    List<StockLock> getByDocNo(String docType, String docNo);
    
    /**
     * 查询即将失效的锁定
     */
    List<StockLock> getExpiringSoon(Integer hours);
}
