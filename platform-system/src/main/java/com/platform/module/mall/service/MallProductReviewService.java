package com.platform.module.mall.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.MallProductReview;
import com.platform.module.mall.vo.ReviewStatVO;
import com.platform.module.mall.vo.ReviewVO;

/**
 * 商品评价 Service 接口
 */
public interface MallProductReviewService extends IService<MallProductReview> {

    /**
     * 提交商品评价
     *
     * @param review 评价信息
     * @param userId 当前用户ID
     * @return 评价ID
     */
    Long submitReview(MallProductReview review, Long userId);

    /**
     * 分页查询商品评价列表
     *
     * @param page      分页参数
     * @param productId 商品ID
     * @param rating    星级筛选（null 表示全部）
     * @return 评价VO分页
     */
    IPage<ReviewVO> pageReviews(Page<MallProductReview> page, Long productId, Integer rating);

    /**
     * 查询商品评价统计
     *
     * @param productId 商品ID
     * @return 统计数据
     */
    ReviewStatVO getReviewStat(Long productId);

    /**
     * 用户点赞评价
     *
     * @param reviewId 评价ID
     * @param userId   用户ID
     */
    void likeReview(Long reviewId, Long userId);

    /**
     * 商家回复评价
     *
     * @param reviewId      评价ID
     * @param replyContent  回复内容
     */
    void replyReview(Long reviewId, String replyContent);

    /**
     * 查询用户是否已对某订单项评价
     *
     * @param orderItemId 订单项ID
     * @param userId      用户ID
     * @return true=已评价
     */
    boolean hasReviewed(Long orderItemId, Long userId);
}
