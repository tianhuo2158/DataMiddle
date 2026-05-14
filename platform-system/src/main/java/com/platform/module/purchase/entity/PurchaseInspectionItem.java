package com.platform.module.purchase.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购质检单明细实体类
 * 
 * @author Platform
 * @date 2026-02-06
 */
@Data
@TableName("purchase_inspection_item")
public class PurchaseInspectionItem implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 质检单ID
     */
    private Long inspectionId;
    
    /**
     * 质检单号
     */
    private String inspectionNo;
    
    /**
     * 行号
     */
    private Integer lineNumber;
    
    // ==================== 关联信息 ====================
    
    /**
     * 收货明细ID
     */
    private Long receiptItemId;
    
    /**
     * 订单明细ID
     */
    private Long orderItemId;
    
    // ==================== 物料信息 ====================
    
    /**
     * 物料ID
     */
    private Long productId;
    
    /**
     * 物料名称
     */
    private String productName;
    
    /**
     * 物料编码
     */
    private String productCode;
    
    /**
     * 规格型号
     */
    private String specification;
    
    /**
     * 单位
     */
    private String unit;
    
    /**
     * 批次号
     */
    private String batchNo;
    
    // ==================== 质检数据 ====================
    
    /**
     * 收货数量
     */
    private BigDecimal receivedQuantity;
    
    /**
     * 送检数量
     */
    private BigDecimal inspectionQuantity;
    
    /**
     * 合格数量
     */
    private BigDecimal qualifiedQuantity;
    
    /**
     * 不合格数量
     */
    private BigDecimal unqualifiedQuantity;
    
    /**
     * 合格率(%)
     */
    private BigDecimal qualifiedRate;
    
    // ==================== 质检结果 ====================
    
    /**
     * 质检状态：PENDING-待检/PASS-合格/FAIL-不合格
     */
    private String qualityStatus;
    
    /**
     * 缺陷类型
     */
    private String defectType;
    
    /**
     * 缺陷描述
     */
    private String defectDescription;
    
    /**
     * 缺陷等级：CRITICAL-致命/MAJOR-严重/MINOR-轻微
     */
    private String defectLevel;
    
    // ==================== 处理决策 ====================
    
    /**
     * 处理决策：INBOUND-入库/RETURN-退货/REWORK-返工
     */
    private String disposalDecision;
    
    /**
     * 备注
     */
    private String remark;
    
    // ==================== 审计字段 ====================
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
}
