package com.platform.module.inventory.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 库存释放请求
 */
@Data
public class StockUnlockRequest {
    
    /** 锁定单号 */
    private String lockNo;
    
    /** 订单号(用于解锁或消耗) */
    private String orderNo;
    
    /** 释放数量(不填则全部释放) */
    private BigDecimal unlockQty;
    
    /** 备注 */
    private String remark;
}
