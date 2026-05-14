package com.platform.module.inventory.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 库存调整原因枚举
 *
 * @author platform
 * @since 2026-01-13
 */
@Getter
@AllArgsConstructor
public enum AdjustmentReason {

    /**
     * 盘盈补录
     */
    INVENTORY_SURPLUS(1, "盘盈补录", "盘点发现实物多于系统库存"),

    /**
     * 盘亏补录
     */
    INVENTORY_LOSS(2, "盘亏补录", "盘点发现实物少于系统库存"),

    /**
     * 损耗报废
     */
    DAMAGE_SCRAP(3, "损耗报废", "商品损坏、过期需要报废"),

    /**
     * 质量问题
     */
    QUALITY_ISSUE(4, "质量问题", "质检不合格退回或报废"),

    /**
     * 系统调整
     */
    SYSTEM_ADJUSTMENT(5, "系统调整", "系统数据纠正"),

    /**
     * 其他原因
     */
    OTHER(99, "其他原因", "其他需要调整库存的情况");

    /**
     * 代码
     */
    private final Integer code;

    /**
     * 名称
     */
    private final String name;

    /**
     * 描述
     */
    private final String description;

    /**
     * 根据代码获取枚举
     */
    public static AdjustmentReason getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (AdjustmentReason reason : values()) {
            if (reason.code.equals(code)) {
                return reason;
            }
        }
        return null;
    }
}
