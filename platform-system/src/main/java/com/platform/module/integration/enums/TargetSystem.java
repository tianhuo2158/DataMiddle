package com.platform.module.integration.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 目标系统枚举
 */
@Getter
@AllArgsConstructor
public enum TargetSystem {

    // ---- 旧系统（存档，不删除，保持历史记录兼容） ----
    WDT("wdt", "旺店通（已停用）"),

    // ---- 新通用Adapter体系（2026-03-31重构） ----
    WMS("wms",  "WMS仓储管理系统"),
    OMS("oms",  "OMS电商订单系统"),
    POS("pos",  "POS门店销售系统"),
    TMS("tms",  "TMS运输管理系统"),
    YML("yml",  "云牧联屠宰ERP");

    private final String code;
    private final String name;

    public static String getNameByCode(String code) {
        for (TargetSystem system : values()) {
            if (system.code.equals(code)) {
                return system.name;
            }
        }
        return null;
    }
}
