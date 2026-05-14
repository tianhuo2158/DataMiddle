package com.platform.module.production.vo;

import com.platform.module.production.entity.ProductionOrderItem;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 生产工单视图对象
 *
 * @author platform
 * @since 2026-01-08
 */
@Data
public class ProductionOrderVO {

    private Long id;
    private String orderNo;
    private Integer orderType;
    private String orderTypeName;
    private Long productId;
    private String productCode;
    private String productName;
    private Long bomId;
    private String bomCode;
    private BigDecimal planQty;
    private BigDecimal actualQty;
    private BigDecimal qualifiedQty;
    private BigDecimal unqualifiedQty;
    private String unit;
    private Long warehouseId;
    private String warehouseName;
    private Long legalEntityId;
    private LocalDateTime planStartTime;
    private LocalDateTime planEndTime;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private Integer status;
    private String statusName;
    private String createPerson;
    private String auditPerson;
    private LocalDateTime auditTime;
    private String startPerson;
    private String finishPerson;
    private BigDecimal materialCost;
    private BigDecimal processingCost;
    private BigDecimal otherCost;
    private BigDecimal totalCost;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 工单物料明细（详情接口时填充） */
    private List<ProductionOrderItem> items;

    /** 良品率 */
    private BigDecimal qualifiedRate;

    public String getOrderTypeName() {
        if (orderType == null) return "";
        return switch (orderType) {
            case 1 -> "成品生产";
            case 2 -> "半成品生产";
            case 3 -> "组装加工";
            default -> "未知";
        };
    }

    public String getStatusName() {
        if (status == null) return "";
        return switch (status) {
            case 1 -> "待审核";
            case 2 -> "待生产";
            case 3 -> "生产中";
            case 4 -> "已完成";
            case 5 -> "已取消";
            default -> "未知";
        };
    }

    public BigDecimal getQualifiedRate() {
        if (actualQty == null || actualQty.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        if (qualifiedQty == null) return BigDecimal.ZERO;
        return qualifiedQty.divide(actualQty, 4, BigDecimal.ROUND_HALF_UP)
                .multiply(new BigDecimal("100")).setScale(2, BigDecimal.ROUND_HALF_UP);
    }
}
