package com.platform.module.production.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 生产工单创建请求DTO
 *
 * @author platform
 * @since 2026-01-08
 */
@Data
public class ProductionOrderRequest {

    /** 工单类型: 1-成品生产 2-半成品生产 3-组装加工 */
    private Integer orderType;

    /** 成品商品ID */
    private Long productId;

    /** 成品商品编码 */
    private String productCode;

    /** BOM ID */
    private Long bomId;

    /** BOM编码 */
    private String bomCode;

    /** 计划生产数量 */
    private BigDecimal planQty;

    /** 单位 */
    private String unit;

    /** 生产仓库ID */
    private Long warehouseId;

    /** 法人主体ID */
    private Long legalEntityId;

    /** 计划开始时间 */
    private LocalDateTime planStartTime;

    /** 计划完成时间 */
    private LocalDateTime planEndTime;

    /** 创建人 */
    private String createPerson;

    /** 备注 */
    private String remark;
}
