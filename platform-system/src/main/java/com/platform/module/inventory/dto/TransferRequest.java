package com.platform.module.inventory.dto;

import lombok.Data;
import java.util.List;

/**
 * 调拨申请请求
 */
@Data
public class TransferRequest {
    
    /** 法人主体ID */
    private Long legalEntityId;
    
    /** 调出仓库ID */
    private Long outWarehouseId;
    
    /** 调入仓库ID */
    private Long inWarehouseId;
    
    /** 调拨类型: 1-正常调拨 2-紧急调拨 */
    private Integer transferType;
    
    /** 申请人 */
    private String applyPerson;
    
    /** 备注 */
    private String remark;
    
    /** 调拨明细 */
    private List<TransferDetailRequest> details;
}
