package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.mall.entity.MemberBehaviorLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface MemberBehaviorLogMapper extends BaseMapper<MemberBehaviorLog> {

    /**
     * 统计某会员各行为类型次数（用于 RFM 计算）
     */
    @Select("SELECT behavior_type, COUNT(*) AS cnt, SUM(amount) AS totalAmount " +
            "FROM member_behavior_log " +
            "WHERE member_id = #{memberId} AND is_deleted = 0 " +
            "GROUP BY behavior_type")
    List<Map<String, Object>> countByMemberGroupByType(@Param("memberId") Long memberId);

    /**
     * 统计会员最近 N 天各品类浏览次数（品类偏好分析）
     */
    @Select("SELECT product_category, COUNT(*) AS cnt " +
            "FROM member_behavior_log " +
            "WHERE member_id = #{memberId} AND behavior_type = 'VIEW_PRODUCT' " +
            "AND behavior_time >= DATE_SUB(NOW(), INTERVAL #{days} DAY) " +
            "AND is_deleted = 0 " +
            "GROUP BY product_category ORDER BY cnt DESC")
    List<Map<String, Object>> categoryPreference(@Param("memberId") Long memberId, @Param("days") int days);

    /**
     * 批量上报（一次最多 100 条）
     */
    int batchInsert(@Param("list") List<MemberBehaviorLog> list);
}
