package com.platform.module.quality.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 录入质检结果请求
 */
@Data
public class CheckResultInput {
    
    private Long detailId;               // 明细ID
    private BigDecimal sampleQty;        // 抽检数量
    private BigDecimal qualifiedQty;     // 合格数量
    private BigDecimal unqualifiedQty;   // 不合格数量
    private Integer checkResult;         // 质检结果: 1-合格 2-不合格
    private String defectType;           // 缺陷类型
    private Integer defectLevel;         // 缺陷等级
    private String defectDescription;    // 缺陷描述
    private String checker;              // 质检员
    private String photoUrls;            // 照片URLs
    private String remark;               // 备注
}
