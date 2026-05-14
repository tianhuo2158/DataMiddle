package com.platform.module.multiwarehouse.util;

import java.math.BigDecimal;

/**
 * Haversine公式：精确计算地球表面两点间的球面距离
 * 精度：误差 < 0.5%（适用于仓库到用户地址的路由决策）
 */
public final class HaversineUtil {

    private HaversineUtil() {}

    /** 地球平均半径（km） */
    private static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * 计算两个坐标点之间的球面距离（km）
     *
     * @param lat1 纬度1（度）
     * @param lon1 经度1（度）
     * @param lat2 纬度2（度）
     * @param lon2 经度2（度）
     * @return 距离（km），精确到小数点后2位
     */
    public static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round(EARTH_RADIUS_KM * c * 100.0) / 100.0;
    }

    /**
     * BigDecimal 重载版（兼容 Warehouse 实体类的 latitude/longitude 字段类型）
     */
    public static double distanceKm(BigDecimal lat1, BigDecimal lon1,
                                     BigDecimal lat2, BigDecimal lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return Double.MAX_VALUE; // 坐标缺失时返回最大值，使该仓库排在最后
        }
        return distanceKm(lat1.doubleValue(), lon1.doubleValue(),
                          lat2.doubleValue(), lon2.doubleValue());
    }

    /**
     * 判断目标点是否在以仓库为圆心的服务半径内
     *
     * @param warehouseLat 仓库纬度
     * @param warehouseLon 仓库经度
     * @param targetLat    目标纬度
     * @param targetLon    目标经度
     * @param serviceRadius 服务半径（km），null 时视为无限制
     * @return true=在服务范围内
     */
    public static boolean isInServiceRadius(BigDecimal warehouseLat, BigDecimal warehouseLon,
                                             double targetLat, double targetLon,
                                             Integer serviceRadius) {
        if (serviceRadius == null || serviceRadius <= 0) return true;
        if (warehouseLat == null || warehouseLon == null) return false;
        double dist = distanceKm(warehouseLat.doubleValue(), warehouseLon.doubleValue(),
                                  targetLat, targetLon);
        return dist <= serviceRadius;
    }
}
