package com.platform.module.purchase.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购质检单实体类
 * 
 * @author Platform
 * @date 2026-02-06
 */
@Data
@TableName("purchase_inspection")
public class PurchaseInspection implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 法人主体ID
     */
    private Long legalEntityId;
    
    /**
     * 质检单号，格式：QC+yyyyMMdd+序号
     */
    private String inspectionNo;
    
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
     * 采购订单ID（数据库字段：purchase_order_id）
     */
    @TableField("purchase_order_id")
    private Long purchaseOrderId;
    
    /**
     * 采购订单号（数据库字段：purchase_order_no）
     */
    @TableField("purchase_order_no")
    private String purchaseOrderNo;
    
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
    
    /**
     * 质检结果：QUALIFIED-合格/UNQUALIFIED-不合格/PARTIAL-部分合格
     */
    private String inspectionResult;
    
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
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    @TableField(fill = FieldFill.INSERT)
    private String createdBy;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;
}
