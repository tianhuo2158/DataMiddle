package com.platform.common.util;

import java.math.BigDecimal;

/**
 * Haversine 球面距离计算工具类
 * 用于根据经纬度精确计算两点间的球面距离（单位：km）
 */
public class HaversineUtil {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private HaversineUtil() {}

    /**
     * 计算两点间球面距离（km）
     *
     * @param lat1 点1纬度
     * @param lng1 点1经度
     * @param lat2 点2纬度
     * @param lng2 点2经度
     * @return 距离（km），保留2位小数
     */
    public static double distance(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double dist = EARTH_RADIUS_KM * c;

        // 保留2位小数
        return Math.round(dist * 100.0) / 100.0;
    }

    /**
     * BigDecimal 重载版本（对应实体类字段类型）
     */
    public static double distance(BigDecimal lat1, BigDecimal lng1, BigDecimal lat2, BigDecimal lng2) {
        if (lat1 == null || lng1 == null || lat2 == null || lng2 == null) {
            return Double.MAX_VALUE;
        }
        return distance(lat1.doubleValue(), lng1.doubleValue(),
                lat2.doubleValue(), lng2.doubleValue());
    }

    /**
     * 判断点是否在指定半径范围内
     *
     * @param lat1         仓库纬度
     * @param lng1         仓库经度
     * @param lat2         目标纬度
     * @param lng2         目标经度
     * @param radiusKm     服务半径（km）
     * @return true=在范围内
     */
    public static boolean isWithinRadius(double lat1, double lng1,
                                         double lat2, double lng2,
                                         double radiusKm) {
        return distance(lat1, lng1, lat2, lng2) <= radiusKm;
    }
}
