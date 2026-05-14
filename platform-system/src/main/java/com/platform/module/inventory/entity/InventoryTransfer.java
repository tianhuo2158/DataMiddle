package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 库存调拨单实体类
 */
@Data
@TableName("inventory_transfer")
public class InventoryTransfer implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("legal_entity_id")
    private Long legalEntityId;
    
    @TableField("transfer_no")
    private String transferNo;
    
    @TableField("transfer_date")
    private LocalDate transferDate;
    
    @TableField("transfer_type")
    private String transferType;
    
    // 调出信息
    @TableField("out_warehouse_id")
    private Long outWarehouseId;
    
    @TableField("out_warehouse_name")
    private String outWarehouseName;
    
    @TableField("out_zone_id")
    private Long outZoneId;
    
    @TableField("out_location")
    private String outLocation;
    
    // 调入信息
    @TableField("in_warehouse_id")
    private Long inWarehouseId;
    
    @TableField("in_warehouse_name")
    private String inWarehouseName;
    
    @TableField("in_zone_id")
    private Long inZoneId;
    
    @TableField("in_location")
    private String inLocation;
    
    // 状态信息
    @TableField("status")
    private Integer status;
    
    // 操作信息
    @TableField("applicant_id")
    private Long applicantId;
    
    @TableField("applicant_name")
    private String applicantName;
    
    @TableField("apply_time")
    private LocalDateTime applyTime;
    
    // 审核信息
    @TableField("reviewer_id")
    private Long reviewerId;
    
    @TableField("reviewer_name")
    private String reviewerName;
    
    @TableField("review_time")
    private LocalDateTime reviewTime;
    
    @TableField("review_result")
    private String reviewResult;
    
    @TableField("review_remark")
    private String reviewRemark;
    
    // 调出信息
    @TableField("out_operator_id")
    private Long outOperatorId;
    
    @TableField("out_operator_name")
    private String outOperatorName;
    
    @TableField("out_time")
    private LocalDateTime outTime;
    
    // 物流信息
    @TableField("logistics_company")
    private String logisticsCompany;
    
    @TableField("logistics_no")
    private String logisticsNo;
    
    @TableField("delivery_time")
    private LocalDateTime deliveryTime;
    
    @TableField("arrival_time")
    private LocalDateTime arrivalTime;
    
    // 入库信息
    @TableField("in_operator_id")
    private Long inOperatorId;
    
    @TableField("in_operator_name")
    private String inOperatorName;
    
    @TableField("in_time")
    private LocalDateTime inTime;
    
    // 统计信息
    @TableField("total_quantity")
    private BigDecimal totalQuantity;
    
    @TableField("total_amount")
    private BigDecimal totalAmount;
    
    @TableField("actual_quantity")
    private BigDecimal actualQuantity;
    
    @TableField("diff_quantity")
    private BigDecimal diffQuantity;
    
    @TableField("reason")
    private String reason;
    
    @TableField("remark")
    private String remark;
    
    @TableField("attachment_url")
    private String attachmentUrl;
    
    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    @TableField(value = "updated_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private String createdBy;
    
    @TableField(value = "updated_by", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;
    
    @TableLogic
    @TableField("deleted")
    private Integer deleted;
}
