package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.mall.entity.SeckillOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SeckillOrderMapper extends BaseMapper<SeckillOrder> {

    /**
     * 查询用户在某活动某商品上的累计购买数量
     */
    @Select("SELECT COALESCE(SUM(quantity), 0) FROM mall_seckill_order " +
            "WHERE activity_id = #{activityId} AND product_id = #{productId} AND user_id = #{userId}")
    int sumUserPurchased(@Param("activityId") Long activityId,
                         @Param("productId") Long productId,
                         @Param("userId") Long userId);
}
