package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存调拨单实体
 */
@Data
@TableName("inv_stock_transfer")
public class StockTransfer {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 调拨单号 */
    private String transferNo;
    
    /** 法人主体ID */
    private Long legalEntityId;
    
    /** 调出仓库ID */
    private Long outWarehouseId;
    
    /** 调入仓库ID */
    private Long inWarehouseId;
    
    /** 调拨类型: 1-正常调拨 2-紧急调拨 */
    private Integer transferType;
    
    /** 状态: 1-待审核 2-已审核 3-调出中 4-已完成 5-已取消 */
    private Integer status;
    
    /** 总数量 */
    private BigDecimal totalQty;
    
    /** 总金额 */
    private BigDecimal totalAmount;
    
    /** 申请人 */
    private String applyPerson;
    
    /** 申请时间 */
    private LocalDateTime applyTime;
    
    /** 审核人 */
    private String auditPerson;
    
    /** 审核时间 */
    private LocalDateTime auditTime;
    
    /** 调出人 */
    private String outPerson;
    
    /** 调出时间 */
    private LocalDateTime outTime;
    
    /** 调入人 */
    private String inPerson;
    
    /** 调入时间 */
    private LocalDateTime inTime;
    
    /** 备注 */
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
