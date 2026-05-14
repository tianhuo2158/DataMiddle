package com.platform.module.inventory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存预警视图对象
 *
 * @author platform
 * @since 2026-01-09
 */
@Data
@Schema(description = "库存预警信息")
public class StockAlertVO {

    @Schema(description = "预警ID")
    private Long id;

    @Schema(description = "预警编号")
    private String alertNo;

    @Schema(description = "预警类型: 1-低于最小库存 2-超过最大库存 3-即将过期 4-已过期 5-库龄超标")
    private Integer alertType;

    @Schema(description = "预警类型名称")
    private String alertTypeName;

    @Schema(description = "预警级别: 1-提示 2-警告 3-严重")
    private Integer alertLevel;

    @Schema(description = "预警级别名称")
    private String alertLevelName;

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
    
    @Schema(description = "仓库编码")
    private String warehouseCode;

    @Schema(description = "仓库名称")
    private String warehouseName;

    @Schema(description = "法人主体ID")
    private Long legalEntityId;

    @Schema(description = "法人主体名称")
    private String legalEntityName;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "当前库存数量")
    private BigDecimal currentQty;
    
    @Schema(description = "当前数量")
    private BigDecimal currentQuantity;
    
    @Schema(description = "阈值数量")
    private BigDecimal thresholdQuantity;

    @Schema(description = "安全库存数量")
    private BigDecimal safetyStockQty;

    @Schema(description = "最小库存数量")
    private BigDecimal minStockQty;

    @Schema(description = "最大库存数量")
    private BigDecimal maxStockQty;

    @Schema(description = "预警内容")
    private String alertMessage;

    @Schema(description = "建议措施")
    private String suggestion;

    @Schema(description = "预警时间")
    private LocalDateTime alertTime;

    @Schema(description = "状态: 1-未处理 2-处理中 3-已处理 4-已忽略")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "处理人")
    private String handler;

    @Schema(description = "处理时间")
    private LocalDateTime handleTime;

    @Schema(description = "处理备注")
    private String handleRemark;

    @Schema(description = "是否已通知")
    private Boolean notified;

    @Schema(description = "通知时间")
    private LocalDateTime notifyTime;

    @Schema(description = "通知方式")
    private String notifyType;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
