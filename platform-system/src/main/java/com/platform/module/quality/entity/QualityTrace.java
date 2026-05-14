package com.platform.module.quality.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 质量追溯记录表
 */
@Data
@TableName("tb_quality_trace")
public class QualityTrace implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String traceNo;              // 追溯编号
    private Long productId;              // 商品ID
    private String productCode;          // 商品编码
    private String productName;          // 商品名称
    private String batchNo;              // 批次号
    private Integer traceType;           // 追溯类型: 1-质检记录 2-不合格记录 3-返工记录 4-报废记录
    private String relatedDocType;       // 关联单据类型
    private String relatedDocNo;         // 关联单据号
    private String operationType;        // 操作类型
    private BigDecimal quantity;         // 数量
    private String result;               // 结果
    private String operator;             // 操作人
    private LocalDateTime operationTime; // 操作时间
    private String description;          // 描述
    private LocalDateTime createTime;    // 创建时间
}
