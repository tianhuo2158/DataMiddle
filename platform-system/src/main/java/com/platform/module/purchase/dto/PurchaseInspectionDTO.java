package com.platform.module.purchase.dto;

import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购质检单DTO
 * 
 * @author Platform
 * @date 2026-02-06
 */
@Data
public class PurchaseInspectionDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    // ==================== 基础信息 ====================
    
    /**
     * 质检单ID
     */
    private Long id;
    
    /**
     * 法人主体ID
     */
    private Long legalEntityId;
    
    /**
     * 质检单号
     */
    private String inspectionNo;
    
    /**
     * 质检日期
     */
    private LocalDate inspectionDate;
    
    // ==================== 关联信息 ====================
    
    /**
     * 收货单ID
     */
    private Long receiptId;
    
    /**
     * 收货单号
     */
    private String receiptNo;
    
    /**
     * 采购订单ID
     */
    private Long orderId;
    
    /**
     * 采购订单号
     */
    private String orderNo;
    
    /**
     * 供应商ID
     */
    private Long supplierId;
    
    /**
     * 供应商名称
     */
    private String supplierName;
    
    /**
     * 仓库ID
     */
    private Long warehouseId;
    
    /**
     * 仓库名称
     */
    private String warehouseName;
    
    // ==================== 质检信息 ====================
    
    /**
     * 质检类型：FULL-全检/SAMPLE-抽检
     */
    private String inspectionType;
    
    /**
     * 抽检比例(%)
     */
    private BigDecimal sampleRate;
    
    /**
     * 质检员
     */
    private String inspector;
    
    /**
     * 质检员ID
     */
    private Long inspectorId;
    
    /**
     * 质检开始时间
     */
    private LocalDateTime inspectionStartTime;
    
    /**
     * 质检结束时间
     */
    private LocalDateTime inspectionEndTime;
    
    // ==================== 质检结果 ====================
    
    /**
     * 状态：1-待质检/2-质检中/3-已完成/4-已审核
     */
    private Integer status;
    
    /**
     * 送检总数量
     */
    private BigDecimal totalQuantity;
    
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
    
    // ==================== 审核信息 ====================
    
    /**
     * 审核人
     */
    private String reviewer;
    
    /**
     * 审核人ID
     */
    private Long reviewerId;
    
    /**
     * 审核时间
     */
    private LocalDateTime reviewTime;
    
    /**
     * 审核意见
     */
    private String reviewOpinion;
    
    /**
     * 审核结果：PASS-通过/REJECT-退回
     */
    private String reviewResult;
    
    // ==================== 处理决策 ====================
    
    /**
     * 处理决策：INBOUND-入库/RETURN-退货/REWORK-返工
     */
    private String disposalDecision;
    
    // ==================== 备注与附件 ====================
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 附件URL
     */
    private String attachmentUrl;
    
    // ==================== 审计字段 ====================
    
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private String createdBy;
    private String updatedBy;
    
    /**
     * 质检明细列表
     */
    private List<PurchaseInspectionItemDTO> items;
    
    // ==================== 质检明细DTO ====================
    
    /**
     * 质检明细DTO
     */
    @Data
    public static class PurchaseInspectionItemDTO implements Serializable {
        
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
