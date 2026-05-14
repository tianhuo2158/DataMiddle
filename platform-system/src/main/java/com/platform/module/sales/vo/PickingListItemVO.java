package com.platform.module.sales.vo;

import lombok.Data;

/**
 * 拣货单明细VO
 *
 * @author platform
 * @since 2026-01-21
 */
@Data
public class PickingListItemVO {

    /**
     * ID
     */
    private Long id;

    /**
     * 拣货单ID
     */
    private Long pickingId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品编码
     */
    private String productCode;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 需求数量
     */
    private Integer requiredQuantity;

    /**
     * 已拣货数量
     */
    private Integer pickedQuantity;

    /**
     * 状态 0-待拣货 1-拣货中 2-已完成
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
