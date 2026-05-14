package com.platform.module.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.sales.entity.SalesReturnItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 销售退货明细Mapper
 *
 * @author system
 * @since 2026-01-17
 */
@Mapper
public interface SalesReturnItemMapper extends BaseMapper<SalesReturnItem> {

    /**
     * 查询某商品的退货总数量
     *
     * @param productId 商品ID
     * @return 退货总数量
     */
    @Select("SELECT COALESCE(SUM(sri.quantity), 0) " +
            "FROM sales_return_item sri " +
            "INNER JOIN sales_return sr ON sri.return_id = sr.id " +
            "WHERE sri.product_id = #{productId} AND sr.status != 9 AND sr.deleted = 0")
    Integer countReturnQuantityByProductId(Long productId);

    /**
     * 查询某批次的退货总数量
     *
     * @param batchNo 批次号
     * @return 退货总数量
     */
    @Select("SELECT COALESCE(SUM(sri.quantity), 0) " +
            "FROM sales_return_item sri " +
            "INNER JOIN sales_return sr ON sri.return_id = sr.id " +
            "WHERE sri.batch_no = #{batchNo} AND sr.status != 9 AND sr.deleted = 0")
    Integer countReturnQuantityByBatchNo(String batchNo);
}
