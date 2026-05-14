package com.platform.module.quality.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 创建不合格品单请求
 */
@Data
public class NonconformingProductRequest {
    
    private Long legalEntityId;          // 法人主体ID
    private Long warehouseId;            // 仓库ID
    private String sourceType;           // 来源类型
    private String sourceDocNo;          // 来源单据号
    private String checkNo;              // 关联质检单号
    private Long productId;              // 商品ID
    private String batchNo;              // 批次号
    private BigDecimal ncQty;            // 不合格数量
    private String ncType;               // 不合格类型
    private Integer ncLevel;             // 不合格等级
    private String ncDescription;        // 不合格描述
    private String responsibleDept;      // 责任部门
    private String responsiblePerson;    // 责任人
    private String photoUrls;            // 照片URLs
    private String remark;               // 备注
}
