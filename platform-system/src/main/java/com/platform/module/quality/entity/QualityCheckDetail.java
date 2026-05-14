package com.platform.module.quality.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 质检单明细表
 */
@Data
@TableName("tb_quality_check_detail")
public class QualityCheckDetail implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long checkId;                // 质检单ID
    private String checkNo;              // 质检单号
    private Long productId;              // 商品ID
    private String productCode;          // 商品编码
    private String productName;          // 商品名称
    private String batchNo;              // 批次号
    private BigDecimal checkQty;         // 质检数量
    private BigDecimal sampleQty;        // 抽检数量
    private BigDecimal qualifiedQty;     // 合格数量
    private BigDecimal unqualifiedQty;   // 不合格数量
    private String defectType;           // 缺陷类型
    private Integer defectLevel;         // 缺陷等级: 1-轻微 2-一般 3-严重 4-致命
    private Integer checkResult;         // 质检结果: 1-合格 2-不合格
    private String checkStandard;        // 质检标准
    private String checkMethod;          // 质检方法
    private String checker;              // 质检员
    private LocalDateTime checkTime;     // 质检时间
    private String defectDescription;    // 缺陷描述
    private String photoUrls;            // 照片URLs
    private Integer status;              // 状态: 1-待检 2-已检
    private String remark;               // 备注
    private LocalDateTime createTime;    // 创建时间
    private LocalDateTime updateTime;    // 更新时间
}
