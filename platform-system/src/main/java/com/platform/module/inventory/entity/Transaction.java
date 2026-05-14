package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 库存事务实体
 *
 * @author platform
 * @since 2026-01-03
 */
@Data
@TableName("inv_transaction")
public class Transaction {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 事务单号
     */
    private String transactionNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 事务类型: 1-入库 2-出库 3-锁定 4-释放 5-调拨
     */
    private Integer transactionType;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 变更前数量
     */
    private Integer beforeQuantity;

    /**
     * 变更后数量
     */
    private Integer afterQuantity;

    /**
     * 业务类型: PURCHASE/SALES/TRANSFER
     */
    private String businessType;

    /**
     * 业务单号
     */
    private String businessNo;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 创建人
     */
    private String createBy;
}
