package com.platform.module.inventory.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 库存调整类型枚举
 *
 * @author platform
 * @since 2026-01-13
 */
@Getter
@AllArgsConstructor
public enum AdjustmentType {

    /**
     * 增加库存
     */
    IN("IN", "增加", "增加库存数量"),

    /**
     * 减少库存
     */
    OUT("OUT", "减少", "减少库存数量");

    /**
     * 代码
     */
    private final String code;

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
    public static AdjustmentType getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (AdjustmentType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
