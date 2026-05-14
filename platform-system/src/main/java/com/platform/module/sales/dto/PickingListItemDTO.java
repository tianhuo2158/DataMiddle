package com.platform.module.sales.dto;

import lombok.Data;

/**
 * 拣货单明细DTO
 *
 * @author platform
 * @since 2026-01-21
 */
@Data
public class PickingListItemDTO {

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 需求数量
     */
    private Integer requiredQuantity;

    /**
     * 已拣货数量
     */
    private Integer pickedQuantity;

    /**
     * 备注
     */
    private String remark;
}
