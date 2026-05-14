package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.StockLock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;

/**
 * 库存锁定Mapper
 */
@Mapper
public interface StockLockMapper extends BaseMapper<StockLock> {

    /**
     * 查询锁定库存数量
     */
    @Select("SELECT IFNULL(SUM(locked_quantity), 0) FROM stock_lock " +
            "WHERE warehouse_id = #{warehouseId} AND product_id = #{productId} AND lock_status = 0")
    BigDecimal getLockedQuantity(@Param("warehouseId") Long warehouseId, 
                                  @Param("productId") Long productId);
}
