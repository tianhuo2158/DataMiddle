package com.platform.module.oms.stock.sync.enums;

/**
 * 同步类型枚举
 */
public enum SyncType {
    
    /**
     * 全量同步
     */
    FULL,
    
    /**
     * 增量同步
     */
    DELTA,
    
    /**
     * 手动同步
     */
    MANUAL
}
