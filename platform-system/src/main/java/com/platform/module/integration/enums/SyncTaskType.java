package com.platform.module.integration.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 同步任务类型枚举
 */
@Getter
@AllArgsConstructor
public enum SyncTaskType {
    
    MASTER_DATA(1, "主数据同步"),
    BUSINESS_DOC(2, "业务单据同步"),
    INVENTORY(3, "库存同步"),
    RECONCILE(4, "对账");

    private final Integer code;
    private final String name;

    public static String getNameByCode(Integer code) {
        for (SyncTaskType type : values()) {
            if (type.code.equals(code)) {
                return type.name;
            }
        }
        return null;
    }
}
