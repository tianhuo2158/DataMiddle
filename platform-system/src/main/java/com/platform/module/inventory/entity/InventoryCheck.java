package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 库存盘点单实体类
 */
@Data
@TableName("inventory_check")
public class InventoryCheck implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("legal_entity_id")
    private Long legalEntityId;
    
    @TableField("check_no")
    private String checkNo;
    
    @TableField("check_date")
    private LocalDate checkDate;
    
    @TableField("check_type")
    private String checkType;
    
    @TableField("warehouse_id")
    private Long warehouseId;
    
    @TableField("warehouse_name")
    private String warehouseName;
    
    @TableField("zone_id")
    private Long zoneId;
    
    @TableField("zone_name")
    private String zoneName;
    
    @TableField("checker_id")
    private Long checkerId;
    
    @TableField("checker_name")
    private String checkerName;
    
    @TableField("check_team")
    private String checkTeam;
    
    @TableField("status")
    private Integer status;
    
    @TableField("check_start_time")
    private LocalDateTime checkStartTime;
    
    @TableField("check_end_time")
    private LocalDateTime checkEndTime;
    
    @TableField("total_sku_count")
    private Integer totalSkuCount;
    
    @TableField("diff_sku_count")
    private Integer diffSkuCount;
    
    @TableField("profit_amount")
    private BigDecimal profitAmount;
    
    @TableField("loss_amount")
    private BigDecimal lossAmount;
    
    @TableField("net_diff_amount")
    private BigDecimal netDiffAmount;
    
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
    
    @TableField("adjusted")
    private Boolean adjusted;
    
    @TableField("adjust_time")
    private LocalDateTime adjustTime;
    
    @TableField("adjust_operator")
    private String adjustOperator;
    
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
