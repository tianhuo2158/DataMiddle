package com.platform.module.integration.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 同步状态枚举
 */
@Getter
@AllArgsConstructor
public enum SyncStatus {
    
    PENDING(1, "待同步"),
    SYNCING(2, "同步中"),
    SUCCESS(3, "同步成功"),
    FAILED(4, "同步失败");

    private final Integer code;
    private final String name;

    public static String getNameByCode(Integer code) {
        for (SyncStatus status : values()) {
            if (status.code.equals(code)) {
                return status.name;
            }
        }
        return null;
    }
}
