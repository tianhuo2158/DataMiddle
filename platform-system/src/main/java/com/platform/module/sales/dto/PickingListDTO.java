package com.platform.module.sales.dto;

import lombok.Data;

import java.util.List;

/**
 * 拣货单DTO
 *
 * @author platform
 * @since 2026-01-21
 */
@Data
public class PickingListDTO {

    /**
     * 销售订单ID
     */
    private Long orderId;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 拣货单明细
     */
    private List<PickingListItemDTO> items;
}
