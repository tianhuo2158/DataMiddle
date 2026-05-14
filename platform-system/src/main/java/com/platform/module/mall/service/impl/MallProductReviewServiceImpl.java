package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.MallMember;
import com.platform.module.mall.entity.MallProductReview;
import com.platform.module.mall.mapper.MallProductReviewMapper;
import com.platform.module.mall.service.IMallMemberService;
import com.platform.module.mall.service.MallProductReviewService;
import com.platform.module.mall.vo.ReviewStatVO;
import com.platform.module.mall.vo.ReviewVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

/**
 * 商品评价 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallProductReviewServiceImpl
        extends ServiceImpl<MallProductReviewMapper, MallProductReview>
        implements MallProductReviewService {

    private final IMallMemberService mallMemberService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitReview(MallProductReview review, Long userId) {
        // 检查是否已评价：幂等处理，已评价则返回已有ID
        if (review.getOrderItemId() != null && hasReviewed(review.getOrderItemId(), userId)) {
            LambdaQueryWrapper<MallProductReview> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MallProductReview::getOrderItemId, review.getOrderItemId())
                   .eq(MallProductReview::getUserId, userId)
                   .last("LIMIT 1");
            MallProductReview existing = getOne(wrapper);
            if (existing != null) {
                return existing.getId();
            }
        }

        review.setUserId(userId);
        review.setStatus(1); // 默认直接显示
        review.setLikeCount(0);

        save(review);
        return review.getId();
    }

    @Override
    public IPage<ReviewVO> pageReviews(Page<MallProductReview> page, Long productId, Integer rating) {
        LambdaQueryWrapper<MallProductReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallProductReview::getProductId, productId)
                .eq(MallProductReview::getStatus, 1);
        if (rating != null) {
            wrapper.eq(MallProductReview::getRating, rating);
        }
        wrapper.orderByDesc(MallProductReview::getCreateTime);

        IPage<MallProductReview> reviewPage = page(page, wrapper);
        return reviewPage.convert(this::convertToVO);
    }

    @Override
    public ReviewStatVO getReviewStat(Long productId) {
        ReviewStatVO stat = baseMapper.selectReviewStat(productId);
        if (stat == null) {
            stat = new ReviewStatVO();
            stat.setProductId(productId);
            stat.setTotalCount(0L);
            stat.setAvgRating(0.0);
            stat.setFiveStar(0L);
            stat.setFourStar(0L);
            stat.setThreeStar(0L);
            stat.setTwoStar(0L);
            stat.setOneStar(0L);
        }
        // 保留1位小数
        if (stat.getAvgRating() != null) {
            stat.setAvgRating(Math.round(stat.getAvgRating() * 10.0) / 10.0);
        }
        return stat;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likeReview(Long reviewId, Long userId) {
        MallProductReview review = getById(reviewId);
        if (review == null) {
            throw new RuntimeException("评价不存在");
        }
        review.setLikeCount((review.getLikeCount() == null ? 0 : review.getLikeCount()) + 1);
        updateById(review);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replyReview(Long reviewId, String replyContent) {
        MallProductReview review = getById(reviewId);
        if (review == null) {
            throw new RuntimeException("评价不存在");
        }
        review.setReplyContent(replyContent);
        review.setReplyTime(LocalDateTime.now());
        updateById(review);
    }

    @Override
    public boolean hasReviewed(Long orderItemId, Long userId) {
        LambdaQueryWrapper<MallProductReview> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallProductReview::getOrderItemId, orderItemId)
                .eq(MallProductReview::getUserId, userId);
        return count(wrapper) > 0;
    }

    // ==================== 私有方法 ====================

    private ReviewVO convertToVO(MallProductReview review) {
        ReviewVO vo = new ReviewVO();
        vo.setId(review.getId());
        vo.setRating(review.getRating());
        vo.setContent(review.getContent());
        vo.setIsAnonymous(review.getIsAnonymous());
        vo.setLikeCount(review.getLikeCount());
        vo.setReplyContent(review.getReplyContent());
        vo.setReplyTime(review.getReplyTime());
        vo.setCreateTime(review.getCreateTime());

        // 处理图片列表
        if (review.getImages() != null && !review.getImages().isEmpty()) {
            vo.setImageList(Arrays.asList(review.getImages().split(",")));
        } else {
            vo.setImageList(Collections.emptyList());
        }

        // 处理匿名
        if (review.getIsAnonymous() != null && review.getIsAnonymous() == 1) {
            vo.setNickname("匿名用户");
            vo.setAvatar("");
        } else {
            try {
                MallMember member = mallMemberService.getById(review.getUserId());
                if (member != null) {
                    vo.setNickname(member.getNickname());
                    vo.setAvatar(member.getAvatarUrl());
                }
            } catch (Exception e) {
                log.warn("查询用户信息失败: userId={}", review.getUserId());
                vo.setNickname("用户" + review.getUserId());
                vo.setAvatar("");
            }
        }

        return vo;
    }
}
