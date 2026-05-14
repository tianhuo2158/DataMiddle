package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 批次信息视图对象
 *
 * @author platform
 * @since 2026-01-07
 */
@Data
@Schema(description = "批次信息视图对象")
public class BatchInfoVO {

    @Schema(description = "批次ID")
    private Long id;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "仓库ID")
    private Long warehouseId;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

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

    @Schema(description = "距离过期天数")
    private Long daysToExpiry;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "采购订单号")
    private String purchaseOrderNo;

    @Schema(description = "单位成本")
    private BigDecimal unitCost;

    @Schema(description = "库存金额")
    private BigDecimal stockAmount;

    @Schema(description = "状态: 1-正常 2-锁定 3-过期")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
