package com.platform.module.sales.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 拣货单VO
 *
 * @author platform
 * @since 2026-01-21
 */
@Data
public class PickingListVO {

    /**
     * ID
     */
    private Long id;

    /**
     * 拣货单号
     */
    private String pickingNo;

    /**
     * 销售订单ID
     */
    private Long orderId;

    /**
     * 销售订单号
     */
    private String orderNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 状态 0-待拣货 1-拣货中 2-已完成 9-已取消
     */
    private Integer status;

    /**
     * 总数量
     */
    private Integer totalQuantity;

    /**
     * 已拣货数量
     */
    private Integer pickedQuantity;

    /**
     * 拣货开始时间
     */
    private LocalDateTime pickStartTime;

    /**
     * 拣货结束时间
     */
    private LocalDateTime pickEndTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 拣货单明细
     */
    private List<PickingListItemVO> items;
}
