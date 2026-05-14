package com.platform.module.inventory.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 调拨明细请求
 */
@Data
public class TransferDetailRequest {
    
    /** 商品ID */
    private Long productId;
    
    /** 调拨数量 */
    private BigDecimal transferQty;
    
    /** 备注 */
    private String remark;
}
