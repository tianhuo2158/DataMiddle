package com.platform.module.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 库存实体
 *
 * @author platform
 * @since 2026-01-03
 */
@Data
@TableName("stock")
public class Stock {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 法人主体ID
     */
    private Long legalEntityId;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 可用库存
     */
    private Integer availableQuantity;

    /**
     * 锁定库存
     */
    private Integer lockedQuantity;

    /**
     * 在途库存
     */
    private Integer inTransitQuantity;

    /**
     * 总库存
     */
    private Integer totalQuantity;

    /**
     * 版本号(乐观锁)
     */
    @Version
    private Integer version;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
