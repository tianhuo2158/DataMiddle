package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 批次库存视图对象
 *
 * @author platform
 * @since 2026-01-09
 */
@Data
@Schema(description = "批次库存信息")
public class BatchStockVO {

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品类型")
    private Integer productType;

    @Schema(description = "商品类型名称")
    private String productTypeName;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "法人主体名称")
    private String legalEntityName;

    @Schema(description = "入库数量")
    private BigDecimal inboundQty;

    @Schema(description = "可用数量")
    private BigDecimal availableQty;

    @Schema(description = "锁定数量")
    private BigDecimal lockedQty;

    @Schema(description = "已出库数量")
    private BigDecimal outboundQty;

    @Schema(description = "入库日期")
    private LocalDateTime inboundDate;

    @Schema(description = "生产日期")
    private LocalDate productionDate;

    @Schema(description = "过期日期")
    private LocalDate expiryDate;

    @Schema(description = "库龄(天)")
    private Long ageInDays;

    @Schema(description = "剩余保质期(天)")
    private Long remainingDays;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "采购订单号")
    private String purchaseOrderNo;

    @Schema(description = "单位成本")
    private BigDecimal unitCost;

    @Schema(description = "总成本")
    private BigDecimal totalCost;

    @Schema(description = "状态: 1-正常 2-锁定 3-过期")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "预警级别: 0-正常 1-注意 2-警告 3-危险")
    private Integer alertLevel;

    @Schema(description = "预警信息")
    private String alertMessage;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
