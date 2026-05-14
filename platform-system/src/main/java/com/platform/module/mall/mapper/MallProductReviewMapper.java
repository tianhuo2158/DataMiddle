package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.mall.entity.MallProductReview;
import com.platform.module.mall.vo.ReviewStatVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 商品评价 Mapper
 */
@Mapper
public interface MallProductReviewMapper extends BaseMapper<MallProductReview> {

    /**
     * 查询商品评价统计（平均分、各星级数量）
     */
    @Select("SELECT product_id AS productId, " +
            "COUNT(*) AS totalCount, " +
            "AVG(rating) AS avgRating, " +
            "SUM(CASE WHEN rating=5 THEN 1 ELSE 0 END) AS fiveStar, " +
            "SUM(CASE WHEN rating=4 THEN 1 ELSE 0 END) AS fourStar, " +
            "SUM(CASE WHEN rating=3 THEN 1 ELSE 0 END) AS threeStar, " +
            "SUM(CASE WHEN rating=2 THEN 1 ELSE 0 END) AS twoStar, " +
            "SUM(CASE WHEN rating=1 THEN 1 ELSE 0 END) AS oneStar " +
            "FROM mall_product_review WHERE product_id=#{productId} AND status=1")
    ReviewStatVO selectReviewStat(@Param("productId") Long productId);
}
