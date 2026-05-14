package com.platform.module.quality.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 创建质检单请求
 */
@Data
public class QualityCheckRequest {
    
    private Long legalEntityId;          // 法人主体ID
    private Long warehouseId;            // 仓库ID
    private Integer checkType;           // 质检类型: 1-入库质检 2-出库质检 3-过程质检 4-抽检
    private String sourceDocType;        // 源单据类型
    private String sourceDocNo;          // 源单据号
    private LocalDateTime planCheckTime; // 计划质检时间
    private String checker;              // 质检员
    private String remark;               // 备注
    
    private List<CheckItemRequest> items; // 质检项目
    
    @Data
    public static class CheckItemRequest {
        private Long productId;          // 商品ID
        private String batchNo;          // 批次号
        private java.math.BigDecimal checkQty; // 质检数量
        private String checkStandard;    // 质检标准
        private String checkMethod;      // 质检方法
    }
}
