package com.platform.module.inventory.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 盘点明细录入
 */
@Data
public class CheckDetailInput {
    
    /** 盘点明细ID */
    private Long detailId;
    
    /** 实盘数量 */
    private BigDecimal actualQty;
    
    /** 盘点人 */
    private String checkPerson;
    
    /** 备注 */
    private String remark;
}
