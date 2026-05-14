package com.platform.module.mall.vo;

import lombok.Data;

/**
 * 商品评价统计VO
 */
@Data
public class ReviewStatVO {

    /** 商品ID */
    private Long productId;

    /** 评价总数 */
    private Long totalCount;

    /** 平均评分 */
    private Double avgRating;

    /** 5星数量 */
    private Long fiveStar;

    /** 4星数量 */
    private Long fourStar;

    /** 3星数量 */
    private Long threeStar;

    /** 2星数量 */
    private Long twoStar;

    /** 1星数量 */
    private Long oneStar;
}
