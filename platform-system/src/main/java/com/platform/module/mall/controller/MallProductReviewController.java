package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.MallProductReview;
import com.platform.module.mall.service.MallProductReviewService;
import com.platform.module.mall.vo.ReviewStatVO;
import com.platform.module.mall.vo.ReviewVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 商品评价 Controller
 */
@Slf4j
@RestController
@RequestMapping("/mall/review")
@RequiredArgsConstructor
@Tag(name = "商品评价管理", description = "提交评价、查询评价、点赞、商家回复")
public class MallProductReviewController {

    private final MallProductReviewService reviewService;

    /**
     * 提交评价
     */
    @PostMapping("/submit")
    @Operation(summary = "提交商品评价")
    public Result<Long> submit(@RequestBody MallProductReview review,
                                @RequestAttribute("userId") Long userId) {
        log.info("提交评价: productId={}, userId={}, rating={}", review.getProductId(), userId, review.getRating());
        try {
            Long id = reviewService.submitReview(review, userId);
            return Result.success("评价提交成功", id);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 查询商品评价列表（分页）
     */
    @GetMapping("/list/{productId}")
    @Operation(summary = "查询商品评价列表")
    public Result<IPage<ReviewVO>> list(
            @Parameter(description = "商品ID", required = true)
            @PathVariable Long productId,
            @Parameter(description = "星级筛选(1-5，不传查全部)")
            @RequestParam(required = false) Integer rating,
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页数量", example = "10")
            @RequestParam(defaultValue = "10") Integer size) {
        log.info("查询评价列表: productId={}, rating={}, current={}", productId, rating, current);
        IPage<ReviewVO> page = reviewService.pageReviews(new Page<>(current, size), productId, rating);
        return Result.success(page);
    }

    /**
     * 查询商品评价统计
     */
    @GetMapping("/stat/{productId}")
    @Operation(summary = "查询商品评价统计（平均分、各星级数量）")
    public Result<ReviewStatVO> stat(
            @Parameter(description = "商品ID", required = true)
            @PathVariable Long productId) {
        log.info("查询评价统计: productId={}", productId);
        ReviewStatVO stat = reviewService.getReviewStat(productId);
        return Result.success(stat);
    }

    /**
     * 点赞评价
     */
    @PostMapping("/like/{reviewId}")
    @Operation(summary = "点赞评价")
    public Result<Void> like(
            @Parameter(description = "评价ID", required = true)
            @PathVariable Long reviewId,
            @RequestAttribute("userId") Long userId) {
        log.info("点赞评价: reviewId={}, userId={}", reviewId, userId);
        try {
            reviewService.likeReview(reviewId, userId);
            return Result.success("点赞成功", null);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 商家回复评价（管理员接口）
     */
    @PostMapping("/reply/{reviewId}")
    @Operation(summary = "商家回复评价（管理员）")
    public Result<Void> reply(
            @Parameter(description = "评价ID", required = true)
            @PathVariable Long reviewId,
            @Parameter(description = "回复内容", required = true)
            @RequestParam String replyContent) {
        log.info("商家回复评价: reviewId={}", reviewId);
        try {
            reviewService.replyReview(reviewId, replyContent);
            return Result.success("回复成功", null);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 检查是否已评价
     */
    @GetMapping("/check")
    @Operation(summary = "检查是否已评价")
    public Result<Boolean> check(
            @Parameter(description = "订单项ID", required = true)
            @RequestParam Long orderItemId,
            @RequestAttribute("userId") Long userId) {
        boolean reviewed = reviewService.hasReviewed(orderItemId, userId);
        return Result.success(reviewed);
    }
}
