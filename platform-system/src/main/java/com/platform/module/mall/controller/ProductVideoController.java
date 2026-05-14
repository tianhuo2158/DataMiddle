package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.ProductVideo;
import com.platform.module.mall.service.ProductVideoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 商品视频 Controller
 * 对应小程序 video/index.js 调用的 /mall/video/list
 */
@Slf4j
@RestController
@RequestMapping("/mall/video")
@Tag(name = "商品视频", description = "视频列表查询")
public class ProductVideoController {

    @Autowired
    private ProductVideoService videoService;

    /**
     * 视频分页列表
     * 小程序调用：GET /mall/video/list?category=lamb&pageNum=1&pageSize=10
     */
    @GetMapping("/list")
    @Operation(summary = "商品视频列表（前端）")
    public Result<IPage<ProductVideo>> list(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            IPage<ProductVideo> page = videoService.pageVideos(category, pageNum, pageSize);
            return Result.success("查询成功", page);
        } catch (Exception e) {
            log.error("查询视频列表失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 增加播放次数
     * 小程序播放视频时调用
     */
    @PostMapping("/{id}/play")
    @Operation(summary = "视频播放计数+1")
    public Result<Void> play(@PathVariable Long id) {
        try {
            videoService.incrPlayCount(id);
            return Result.success();
        } catch (Exception e) {
            log.error("更新播放次数失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 视频详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "视频详情")
    public Result<ProductVideo> detail(@PathVariable Long id) {
        try {
            ProductVideo video = videoService.getById(id);
            if (video == null) return Result.fail("视频不存在");
            return Result.success("查询成功", video);
        } catch (Exception e) {
            log.error("查询视频详情失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
