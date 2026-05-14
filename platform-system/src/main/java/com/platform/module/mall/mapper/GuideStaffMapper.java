package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.GuideStaff;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface GuideStaffMapper extends BaseMapper<GuideStaff> {

    /**
     * 分页查询导购员（含业绩统计）
     */
    @Select("<script>" +
            "SELECT g.*, " +
            "COUNT(o.id) AS totalOrders, " +
            "COALESCE(SUM(o.order_amount), 0) AS totalAmount " +
            "FROM mall_guide_staff g " +
            "LEFT JOIN mall_guide_staff_order o ON g.id = o.staff_id " +
            "<where>" +
            "  <if test='storeId != null'>AND g.store_id = #{storeId}</if>" +
            "  <if test='name != null and name != \"\"'>AND g.name LIKE CONCAT('%',#{name},'%')</if>" +
            "  <if test='status != null'>AND g.status = #{status}</if>" +
            "</where>" +
            "GROUP BY g.id " +
            "ORDER BY g.create_time DESC" +
            "</script>")
    IPage<Map<String, Object>> pageWithStats(Page<Map<String, Object>> page,
                                              @Param("storeId") Long storeId,
                                              @Param("name") String name,
                                              @Param("status") Integer status);

    /**
     * 查询导购员业绩详情（按商品汇总）
     */
    @Select("SELECT p.product_name, COUNT(oi.id) AS saleCount, SUM(oi.product_price * oi.quantity) AS saleAmount " +
            "FROM mall_guide_staff_order go_ " +
            "JOIN mall_order mo ON go_.order_no = mo.order_no " +
            "JOIN mall_order_item oi ON mo.order_no = oi.order_no " +
            "JOIN tb_product p ON oi.product_id = p.id " +
            "WHERE go_.staff_id = #{staffId} " +
            "GROUP BY p.id, p.product_name " +
            "ORDER BY saleAmount DESC")
    List<Map<String, Object>> getStaffProductStats(@Param("staffId") Long staffId);
}
