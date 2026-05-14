package com.platform.module.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.sales.entity.SalesReturn;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 销售退货Mapper
 *
 * @author system
 * @since 2026-01-17
 */
@Mapper
public interface SalesReturnMapper extends BaseMapper<SalesReturn> {

    /**
     * 查询某订单的退货总数量
     *
     * @param orderId 订单ID
     * @return 退货总数量
     */
    @Select("SELECT COALESCE(SUM(total_quantity), 0) FROM sales_return " +
            "WHERE order_id = #{orderId} AND status != 9 AND deleted = 0")
    Integer countReturnQuantityByOrderId(Long orderId);

    /**
     * 查询某订单的退货总金额
     *
     * @param orderId 订单ID
     * @return 退货总金额
     */
    @Select("SELECT COALESCE(SUM(total_amount), 0) FROM sales_return " +
            "WHERE order_id = #{orderId} AND status != 9 AND deleted = 0")
    java.math.BigDecimal sumReturnAmountByOrderId(Long orderId);
}
