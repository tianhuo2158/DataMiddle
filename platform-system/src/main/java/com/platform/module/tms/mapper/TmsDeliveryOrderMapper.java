package com.platform.module.tms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.tms.entity.TmsDeliveryOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface TmsDeliveryOrderMapper extends BaseMapper<TmsDeliveryOrder> {

    @Select("SELECT status, COUNT(*) AS cnt FROM tms_delivery_order GROUP BY status")
    List<Map<String, Object>> countByStatus();

    @Select("SELECT carrier_code, carrier_name, COUNT(*) AS order_count " +
            "FROM tms_delivery_order " +
            "WHERE DATE(create_time) >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
            "GROUP BY carrier_code, carrier_name " +
            "ORDER BY order_count DESC LIMIT 5")
    List<Map<String, Object>> topCarriers();

    @Select("SELECT source_platform, COUNT(*) AS cnt " +
            "FROM tms_delivery_order " +
            "WHERE DATE(create_time) >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +
            "GROUP BY source_platform")
    List<Map<String, Object>> countByPlatform();

    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m-%d') AS day, COUNT(*) AS cnt " +
            "FROM tms_delivery_order " +
            "WHERE create_time >= DATE_SUB(NOW(), INTERVAL 14 DAY) " +
            "GROUP BY day ORDER BY day")
    List<Map<String, Object>> dailyOrderTrend();

    @Select("SELECT COUNT(*) FROM tms_delivery_order " +
            "WHERE status IN (0, 1, 2, 3)")
    Long countInTransit();
}
