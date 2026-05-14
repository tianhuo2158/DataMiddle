package com.platform.module.production.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 生产入库单视图对象
 *
 * @author platform
 * @since 2026-01-09
 */
@Data
public class ProductionInboundVO {

    private Long id;
    private String inboundNo;
    private Long orderId;
    private String orderNo;
    private Long productId;
    private String productCode;
    private String productName;
    private BigDecimal inboundQty;
    private BigDecimal qualifiedQty;
    private BigDecimal unqualifiedQty;
    private String unit;
    private Long warehouseId;
    private String warehouseName;
    private Long legalEntityId;
    private String batchNo;
    private LocalDate productionDate;
    private LocalDate expiryDate;
    private BigDecimal unitCost;
    private BigDecimal totalCost;
    private Integer status;
    private String statusName;
    private String inboundPerson;
    private String auditor;
    private LocalDateTime auditTime;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 良品率 */
    private BigDecimal qualifiedRate;

    public String getStatusName() {
        if (status == null) return "";
        return switch (status) {
            case 1 -> "待审核";
            case 2 -> "已入库";
            case 3 -> "已取消";
            default -> "未知";
        };
    }

    public BigDecimal getQualifiedRate() {
        if (inboundQty == null || inboundQty.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        if (qualifiedQty == null) return BigDecimal.ZERO;
        return qualifiedQty.divide(inboundQty, 4, BigDecimal.ROUND_HALF_UP)
                .multiply(new BigDecimal("100")).setScale(2, BigDecimal.ROUND_HALF_UP);
    }
}
