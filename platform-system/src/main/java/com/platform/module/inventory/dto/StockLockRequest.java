package com.platform.module.inventory.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 库存锁定请求
 */
@Data
public class StockLockRequest {
    
    /** 商品ID */
    private Long productId;
    
    /** 仓库ID */
    private Long warehouseId;
    
    /** 法人主体ID */
    private Long legalEntityId;
    
    /** 锁定数量 */
    private BigDecimal lockQty;
    
    /** 锁定数量(测试脚本使用此字段名) */
    private Integer lockQuantity;
    
    /** 订单号(测试脚本使用此字段名) */
    private String orderNo;
    
    /** 单据类型 */
    private String docType;
    
    /** 单据号 */
    private String docNo;
    
    /** 锁定小时数(可选,默认24小时) */
    private Integer lockHours;
    
    /** 备注 */
    private String remark;
    
    /**
     * 获取锁定数量（兼容两种字段名）
     */
    public BigDecimal getLockQty() {
        if (lockQty != null) {
            return lockQty;
        }
        if (lockQuantity != null) {
            return new BigDecimal(lockQuantity);
        }
        return BigDecimal.ZERO;
    }
    
    /**
     * 获取单据号（兼容两种字段名）
     */
    public String getDocNo() {
        if (docNo != null) {
            return docNo;
        }
        return orderNo;
    }
}
