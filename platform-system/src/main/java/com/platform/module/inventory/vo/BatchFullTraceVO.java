package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 批次全链路追溯视图对象
 *
 * @author platform
 * @since 2026-01-09
 */
@Data
@Schema(description = "批次全链路追溯")
public class BatchFullTraceVO {

    // ========== 批次基本信息 ==========
    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品编码")
    private String productCode;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "入库数量")
    private BigDecimal inboundQty;

    @Schema(description = "当前可用数量")
    private BigDecimal availableQty;

    @Schema(description = "已出库数量")
    private BigDecimal outboundQty;

    @Schema(description = "入库日期")
    private LocalDateTime inboundDate;

    @Schema(description = "生产日期")
    private LocalDate productionDate;

    @Schema(description = "过期日期")
    private LocalDate expiryDate;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    // ========== 采购信息 ==========
    @Schema(description = "采购信息")
    private PurchaseInfo purchaseInfo;

    // ========== 生产信息 ==========
    @Schema(description = "生产信息")
    private ProductionInfo productionInfo;

    // ========== 质检信息 ==========
    @Schema(description = "质检信息")
    private List<QualityInfo> qualityInfoList;

    // ========== 库存流转记录 ==========
    @Schema(description = "库存流转记录")
    private List<InventoryMovement> inventoryMovements;

    // ========== 销售出库记录 ==========
    @Schema(description = "销售出库记录")
    private List<SalesDelivery> salesDeliveries;

    // ========== 追溯记录 ==========
    @Schema(description = "追溯记录")
    private List<BatchTraceVO> traceRecords;

    /**
     * 采购信息
     */
    @Data
    @Schema(description = "采购信息")
    public static class PurchaseInfo {
        @Schema(description = "采购订单号")
        private String orderNo;

        @Schema(description = "供应商ID")
        private Long supplierId;

        @Schema(description = "供应商名称")
        private String supplierName;

        @Schema(description = "采购数量")
        private BigDecimal quantity;

        @Schema(description = "单位成本")
        private BigDecimal unitCost;

        @Schema(description = "总成本")
        private BigDecimal totalCost;

        @Schema(description = "采购日期")
        private LocalDateTime purchaseDate;

        @Schema(description = "入库日期")
        private LocalDateTime receiptDate;

        @Schema(description = "采购员")
        private String purchaser;
    }

    /**
     * 生产信息
     */
    @Data
    @Schema(description = "生产信息")
    public static class ProductionInfo {
        @Schema(description = "生产订单号")
        private String orderNo;

        @Schema(description = "生产任务号")
        private String taskNo;

        @Schema(description = "生产数量")
        private BigDecimal quantity;

        @Schema(description = "生产日期")
        private LocalDate productionDate;

        @Schema(description = "完工日期")
        private LocalDateTime completionDate;

        @Schema(description = "生产车间")
        private String workshop;

        @Schema(description = "操作人")
        private String operator;

        @Schema(description = "BOM信息")
        private List<BomMaterial> bomMaterials;
    }

    /**
     * BOM物料
     */
    @Data
    @Schema(description = "BOM物料")
    public static class BomMaterial {
        @Schema(description = "物料ID")
        private Long materialId;

        @Schema(description = "物料名称")
        private String materialName;

        @Schema(description = "批次号")
        private String batchNo;

        @Schema(description = "使用数量")
        private BigDecimal quantity;

        @Schema(description = "单位")
        private String unit;
    }

    /**
     * 质检信息
     */
    @Data
    @Schema(description = "质检信息")
    public static class QualityInfo {
        @Schema(description = "质检单号")
        private String inspectionNo;

        @Schema(description = "质检类型")
        private String inspectionType;

        @Schema(description = "质检结果: 1-合格 2-不合格")
        private Integer result;

        @Schema(description = "质检日期")
        private LocalDateTime inspectionDate;

        @Schema(description = "质检员")
        private String inspector;

        @Schema(description = "质检项目")
        private List<QualityItem> items;
    }

    /**
     * 质检项目
     */
    @Data
    @Schema(description = "质检项目")
    public static class QualityItem {
        @Schema(description = "项目名称")
        private String itemName;

        @Schema(description = "检测结果")
        private String result;

        @Schema(description = "标准值")
        private String standardValue;

        @Schema(description = "实际值")
        private String actualValue;

        @Schema(description = "是否合格")
        private Boolean qualified;
    }

    /**
     * 库存流转
     */
    @Data
    @Schema(description = "库存流转")
    public static class InventoryMovement {
        @Schema(description = "流转类型: 调拨/盘点/锁定/释放")
        private String movementType;

        @Schema(description = "源仓库")
        private String fromWarehouse;

        @Schema(description = "目标仓库")
        private String toWarehouse;

        @Schema(description = "数量")
        private BigDecimal quantity;

        @Schema(description = "流转日期")
        private LocalDateTime movementDate;

        @Schema(description = "单据号")
        private String docNo;

        @Schema(description = "操作人")
        private String operator;

        @Schema(description = "备注")
        private String remark;
    }

    /**
     * 销售出库
     */
    @Data
    @Schema(description = "销售出库")
    public static class SalesDelivery {
        @Schema(description = "销售订单号")
        private String salesOrderNo;

        @Schema(description = "出库单号")
        private String deliveryNo;

        @Schema(description = "客户ID")
        private Long customerId;

        @Schema(description = "客户名称")
        private String customerName;

        @Schema(description = "出库数量")
        private BigDecimal quantity;

        @Schema(description = "出库日期")
        private LocalDateTime deliveryDate;

        @Schema(description = "渠道类型")
        private String channelType;

        @Schema(description = "门店/终端")
        private String terminal;
    }
}
