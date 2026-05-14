package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.mall.entity.GuideStaffOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface GuideStaffOrderMapper extends BaseMapper<GuideStaffOrder> {

    /**
     * 查询导购员业绩汇总（总计）
     */
    @Select("SELECT staff_id, staff_name, " +
            "COUNT(*) AS totalOrders, " +
            "COALESCE(SUM(order_amount), 0) AS totalAmount " +
            "FROM mall_guide_staff_order " +
            "WHERE staff_id = #{staffId} " +
            "GROUP BY staff_id, staff_name")
    Map<String, Object> sumByStaffId(@Param("staffId") Long staffId);

    /**
     * 今日订单数与金额
     */
    @Select("SELECT COUNT(*) AS todayOrders, COALESCE(SUM(order_amount), 0) AS todayAmount " +
            "FROM mall_guide_staff_order " +
            "WHERE staff_id = #{staffId} AND DATE(create_time) = CURDATE()")
    Map<String, Object> sumToday(@Param("staffId") Long staffId);

    /**
     * 本周订单数与金额（自然周一到今天）
     */
    @Select("SELECT COUNT(*) AS weekOrders, COALESCE(SUM(order_amount), 0) AS weekAmount " +
            "FROM mall_guide_staff_order " +
            "WHERE staff_id = #{staffId} " +
            "AND YEARWEEK(create_time, 1) = YEARWEEK(CURDATE(), 1)")
    Map<String, Object> sumThisWeek(@Param("staffId") Long staffId);

    /**
     * 本月订单数与金额
     */
    @Select("SELECT COUNT(*) AS monthOrders, COALESCE(SUM(order_amount), 0) AS monthAmount " +
            "FROM mall_guide_staff_order " +
            "WHERE staff_id = #{staffId} " +
            "AND DATE_FORMAT(create_time, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m')")
    Map<String, Object> sumThisMonth(@Param("staffId") Long staffId);

    /**
     * 近N个月每月业绩（按月分组，用于趋势图）
     */
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') AS month, " +
            "COUNT(*) AS orders, COALESCE(SUM(order_amount), 0) AS amount " +
            "FROM mall_guide_staff_order " +
            "WHERE staff_id = #{staffId} " +
            "AND create_time >= DATE_SUB(CURDATE(), INTERVAL #{months} MONTH) " +
            "GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
            "ORDER BY month ASC")
    List<Map<String, Object>> monthlyTrend(@Param("staffId") Long staffId, @Param("months") int months);

    /**
     * 近N周每周业绩（按自然周分组）
     */
    @Select("SELECT YEARWEEK(create_time, 1) AS yw, " +
            "MIN(DATE(create_time)) AS weekStart, " +
            "COUNT(*) AS orders, COALESCE(SUM(order_amount), 0) AS amount " +
            "FROM mall_guide_staff_order " +
            "WHERE staff_id = #{staffId} " +
            "AND create_time >= DATE_SUB(CURDATE(), INTERVAL #{weeks} WEEK) " +
            "GROUP BY YEARWEEK(create_time, 1) " +
            "ORDER BY yw ASC")
    List<Map<String, Object>> weeklyTrend(@Param("staffId") Long staffId, @Param("weeks") int weeks);

    /**
     * 导购员代客下单商品排行（按销售额降序）
     */
    @Select("SELECT p.product_name AS productName, p.product_code AS productCode, " +
            "COUNT(oi.id) AS saleCount, " +
            "COALESCE(SUM(oi.product_price * oi.quantity), 0) AS saleAmount " +
            "FROM mall_guide_staff_order go_ " +
            "JOIN mall_order mo ON go_.order_no = mo.order_no " +
            "JOIN mall_order_item oi ON mo.order_no = oi.order_no " +
            "JOIN tb_product p ON oi.product_id = p.id " +
            "WHERE go_.staff_id = #{staffId} " +
            "GROUP BY p.id, p.product_name, p.product_code " +
            "ORDER BY saleAmount DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> productRank(@Param("staffId") Long staffId, @Param("limit") int limit);

    /**
     * 导购员代客下单历史列表（分页用，最近N条）
     */
    @Select("SELECT go_.id, go_.order_no AS orderNo, go_.order_amount AS orderAmount, " +
            "go_.create_time AS createTime, " +
            "mo.status AS orderStatus " +
            "FROM mall_guide_staff_order go_ " +
            "LEFT JOIN mall_order mo ON go_.order_no = mo.order_no " +
            "WHERE go_.staff_id = #{staffId} " +
            "ORDER BY go_.create_time DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> recentOrders(@Param("staffId") Long staffId, @Param("limit") int limit);

    /**
     * 按门店汇总业绩排行
     */
    @Select("SELECT g.id, g.name, g.nickname, " +
            "COUNT(o.id) AS totalOrders, " +
            "COALESCE(SUM(o.order_amount), 0) AS totalAmount " +
            "FROM mall_guide_staff g " +
            "LEFT JOIN mall_guide_staff_order o ON g.id = o.staff_id " +
            "WHERE g.store_id = #{storeId} AND g.status = 1 " +
            "GROUP BY g.id, g.name, g.nickname " +
            "ORDER BY totalAmount DESC")
    List<Map<String, Object>> rankByStore(@Param("storeId") Long storeId);
}
