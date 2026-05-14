package com.platform.module.purchase.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购申请单明细实体类
 */
@Data
@TableName("tb_purchase_request_item")
public class PurchaseRequestItem {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 申请单ID
     */
    private Long requestId;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品编码
     */
    private String productCode;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 规格型号
     */
    private String spec;
    
    /**
     * 单位
     */
    private String unit;
    
    /**
     * 申请数量
     */
    private BigDecimal requestQuantity;
    
    /**
     * 预估单价
     */
    private BigDecimal estimatedPrice;
    
    /**
     * 预估金额
     */
    private BigDecimal estimatedAmount;
    
    /**
     * 需求日期
     */
    private LocalDateTime needDate;
    
    /**
     * 用途说明
     */
    private String usagePurpose;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    private String createdBy;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    /**
     * 删除标记：0-未删除 1-已删除
     */
    @TableLogic
    private Integer isDeleted;
}
