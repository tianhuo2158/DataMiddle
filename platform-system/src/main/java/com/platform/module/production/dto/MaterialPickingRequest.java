package com.platform.module.production.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 生产领料请求DTO
 *
 * @author platform
 * @since 2026-01-08
 */
@Data
public class MaterialPickingRequest {

    /** 生产工单ID */
    private Long orderId;

    /** 生产工单编号 */
    private String orderNo;

    /** 仓库ID */
    private Long warehouseId;

    /** 法人主体ID */
    private Long legalEntityId;

    /** 领料人 */
    private String picker;

    /** 领料明细列表 */
    private List<MaterialPickingItemDTO> items;

    /** 备注 */
    private String remark;

    @Data
    public static class MaterialPickingItemDTO {
        /** 工单明细ID */
        private Long orderItemId;

        /** 物料ID */
        private Long materialId;

        /** 物料编码 */
        private String materialCode;

        /** 需求数量 */
        private BigDecimal requiredQty;

        /** 实际领料数量 */
        private BigDecimal actualQty;

        /** 批次号 */
        private String batchNo;

        /** 备注 */
        private String remark;
    }
}
