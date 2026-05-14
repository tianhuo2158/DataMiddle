package com.platform.module.presale.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.presale.entity.ProductPresaleConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProductPresaleConfigMapper extends BaseMapper<ProductPresaleConfig> {

    /**
     * 按活动查询所有有效商品配置
     */
    @Select("SELECT * FROM product_presale_config WHERE activity_id = #{activityId} AND is_deleted = 0 AND status = 'ACTIVE'")
    List<ProductPresaleConfig> selectByActivityId(Long activityId);

    /**
     * 查询活动+商品的配置（唯一）
     */
    @Select("SELECT * FROM product_presale_config WHERE activity_id = #{activityId} AND product_id = #{productId} AND is_deleted = 0 LIMIT 1")
    ProductPresaleConfig selectByActivityAndProduct(Long activityId, Long productId);
}
