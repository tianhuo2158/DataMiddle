package com.platform.module.purchase.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购入库明细实体类
 */
@Data
@TableName("tb_purchase_inbound_item")
public class PurchaseInboundItem {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long inboundId;             // 入库单ID
    private String inboundNo;           // 入库单号
    
    private Long productId;             // 商品ID
    private String productCode;         // 商品编码
    private String productName;         // 商品名称
    private String specification;       // 规格型号
    private String unit;                // 单位
    
    private String batchNo;             // 批次号
    private LocalDate productionDate;   // 生产日期
    private LocalDate expireDate;       // 过期日期
    
    private String locationCode;        // 库位编码
    private String locationName;        // 库位名称
    
    private BigDecimal inboundQuantity; // 入库数量
    private BigDecimal qualifiedQuantity; // 合格数量
    private BigDecimal unqualifiedQuantity; // 不合格数量
    
    private BigDecimal unitPrice;       // 单价
    private BigDecimal totalAmount;     // 金额小计
    private BigDecimal unitCost;        // 单位成本
    private BigDecimal totalCost;       // 成本小计
    
    private Long legalEntityId;         // 法人主体ID
    
    private String remark;              // 备注
    private String createdBy;           // 创建人
    private LocalDateTime createdTime;  // 创建时间
    private String updatedBy;           // 更新人
    private LocalDateTime updatedTime;  // 更新时间
    
    @TableLogic
    private Integer deleted;            // 删除标记
}
