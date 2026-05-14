package com.platform.module.finance.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成本事务实体类
 *
 * @author platform
 * @since 2026-01-15
 */
@Data
@TableName("cost_transaction")
@Schema(description = "成本事务")
public class CostTransaction implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "事务单号")
    private String transactionNo;

    @Schema(description = "事务类型 PURCHASE/PRODUCTION/SALES/ADJUSTMENT")
    private String transactionType;

    @Schema(description = "单据类型")
    private String docType;

    @Schema(description = "单据号")
    private String docNo;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库编码")
    private String warehouseCode;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;
    
    @Schema(description = "法人主体编码")
    private String legalEntityCode;

    @Schema(description = "数量(正数入库/负数出库)")
    private BigDecimal quantity;

    @Schema(description = "单位成本")
    private BigDecimal unitCost;

    @Schema(description = "总成本")
    private BigDecimal totalCost;
    
    @Schema(description = "总金额")
    private BigDecimal amount;

    @Schema(description = "材料成本")
    private BigDecimal materialCost;

    @Schema(description = "人工成本")
    private BigDecimal laborCost;

    @Schema(description = "制造费用")
    private BigDecimal overheadCost;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "事务日期")
    private LocalDateTime transactionDate;
    
    @Schema(description = "事务时间")
    private LocalDateTime transactionTime;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
