package com.platform.module.purchase.vo;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购质检单VO
 * 
 * @author Platform
 * @date 2026-02-06
 */
@Data
public class PurchaseInspectionVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    // ==================== 基础信息 ====================
    
    private Long id;
    private Long legalEntityId;
    private String inspectionNo;
    private LocalDate inspectionDate;
    
    // ==================== 关联信息 ====================
    
    private Long receiptId;
    private String receiptNo;
    private Long orderId;
    private String orderNo;
    private Long supplierId;
    private String supplierName;
    private Long warehouseId;
    private String warehouseName;
    
    // ==================== 质检信息 ====================
    
    private String inspectionType;
    private BigDecimal sampleRate;
    private String inspector;
    private Long inspectorId;
    private LocalDateTime inspectionStartTime;
    private LocalDateTime inspectionEndTime;
    
    // ==================== 质检结果 ====================
    
    private Integer status;
    private String statusName;
    private BigDecimal totalQuantity;
    private BigDecimal qualifiedQuantity;
    private BigDecimal unqualifiedQuantity;
    private BigDecimal qualifiedRate;
    
    // ==================== 审核信息 ====================
    
    private String reviewer;
    private Long reviewerId;
    private LocalDateTime reviewTime;
    private String reviewOpinion;
    private String reviewResult;
    
    // ==================== 处理决策 ====================
    
    private String disposalDecision;
    
    // ==================== 备注与附件 ====================
    
    private String remark;
    private String attachmentUrl;
    
    // ==================== 审计字段 ====================
    
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private String createdBy;
    private String updatedBy;
    
    /**
     * 质检明细列表
     */
    private List<PurchaseInspectionItemVO> items;
    
    // ==================== 质检明细VO ====================
    
    /**
     * 质检明细VO
     */
    @Data
    public static class PurchaseInspectionItemVO implements Serializable {
        
        private Long id;
        private Long inspectionId;
        private String inspectionNo;
        private Integer lineNumber;
        
        // 关联信息
        private Long receiptItemId;
        private Long orderItemId;
        
        // 物料信息
        private Long productId;
        private String productName;
        private String productCode;
        private String specification;
        private String unit;
        private String batchNo;
        
        // 质检数据
        private BigDecimal receivedQuantity;
        private BigDecimal inspectionQuantity;
        private BigDecimal qualifiedQuantity;
        private BigDecimal unqualifiedQuantity;
        private BigDecimal qualifiedRate;
        
        // 质检结果
        private String qualityStatus;
        private String qualityStatusName;
        private String defectType;
        private String defectDescription;
        private String defectLevel;
        
        // 处理决策
        private String disposalDecision;
        private String remark;
        
        // 审计字段
        private LocalDateTime createdTime;
        private LocalDateTime updatedTime;
    }
}
