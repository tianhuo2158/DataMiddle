package com.platform.module.purchase.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购入库单实体类
 */
@Data
@TableName("tb_purchase_inbound")
public class PurchaseInbound {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String inboundNo;           // 入库单号
    private Long inspectionId;          // 质检单ID
    private Long receiptId;             // 收货单ID
    private Long orderId;               // 采购订单ID
    private Long requestId;             // 采购申请ID
    
    private Long supplierId;            // 供应商ID
    private String supplierName;        // 供应商名称
    
    private Long warehouseId;           // 仓库ID
    private String warehouseName;       // 仓库名称
    
    private String inboundType;         // 入库类型
    private LocalDateTime inboundDate;  // 入库日期
    private Long operatorId;            // 操作员ID
    private String operatorName;        // 操作员姓名
    
    private BigDecimal totalAmount;     // 入库金额
    private BigDecimal freightAmount;   // 运费
    private BigDecimal otherAmount;     // 其他费用
    private BigDecimal totalCost;       // 总成本
    
    private String status;              // 状态
    
    private Long auditorId;             // 审核人ID
    private String auditorName;         // 审核人姓名
    private LocalDateTime auditTime;    // 审核时间
    private String auditRemark;         // 审核备注
    
    private Long legalEntityId;         // 法人主体ID
    
    private String remark;              // 备注
    private String createdBy;           // 创建人
    private LocalDateTime createdTime;  // 创建时间
    private String updatedBy;           // 更新人
    private LocalDateTime updatedTime;  // 更新时间
    
    @TableLogic
    private Integer deleted;            // 删除标记
}
