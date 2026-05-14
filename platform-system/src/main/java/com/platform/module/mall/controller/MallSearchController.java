package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.common.result.Result;
import com.platform.module.mall.dto.ProductListVO;
import com.platform.module.mall.service.MallSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 小程序商城 - 商品搜索Controller
 *
 * @author platform
 * @since 2026-03-16
 */
@Slf4j
@RestController
@RequestMapping("/mall/search")
@RequiredArgsConstructor
@Tag(name = "小程序商城 - 商品搜索", description = "搜索商品、搜索历史、热搜词、联想词")
public class MallSearchController {

    private final MallSearchService mallSearchService;

    /**
     * 搜索商品（分页）
     */
    @Operation(summary = "搜索商品", description = "按关键词搜索商品，支持价格区间、排序")
    @GetMapping("/products")
    public Result<IPage<ProductListVO>> search(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "排序方式：default/new/price_asc/price_desc") @RequestParam(defaultValue = "default") String sortBy,
            @Parameter(description = "最低价格") @RequestParam(required = false) Double minPrice,
            @Parameter(description = "最高价格") @RequestParam(required = false) Double maxPrice,
            @RequestAttribute(value = "userId", required = false) Long userId) {

        log.info("搜索商品: keyword={}, current={}, size={}, sortBy={}, userId={}", keyword, current, size, sortBy, userId);
        IPage<ProductListVO> result = mallSearchService.search(keyword, current, size, userId, sortBy, minPrice, maxPrice);
        return Result.success(result);
    }

    /**
     * 获取搜索历史
     */
    @Operation(summary = "获取搜索历史", description = "获取当前用户最近的搜索记录")
    @GetMapping("/history")
    public Result<List<String>> getHistory(
            @Parameter(description = "返回条数", example = "10") @RequestParam(defaultValue = "10") Integer limit,
            @RequestAttribute(value = "userId", required = false) Long userId) {

        log.info("获取搜索历史: userId={}", userId);
        List<String> history = mallSearchService.getSearchHistory(userId, limit);
        return Result.success(history);
    }

    /**
     * 删除搜索历史
     */
    @Operation(summary = "删除搜索历史", description = "删除指定关键词的搜索历史，不传keyword则清空全部")
    @DeleteMapping("/history")
    public Result<Void> deleteHistory(
            @Parameter(description = "关键词，为空则清空全部") @RequestParam(required = false) String keyword,
            @RequestAttribute(value = "userId", required = false) Long userId) {

        log.info("删除搜索历史: userId={}, keyword={}", userId, keyword);
        mallSearchService.deleteSearchHistory(userId, keyword);
        return Result.success();
    }

    /**
     * 获取热搜词
     */
    @Operation(summary = "获取热搜词", description = "获取全站搜索次数最多的关键词")
    @GetMapping("/hot")
    public Result<List<String>> hotKeywords(
            @Parameter(description = "返回条数", example = "10") @RequestParam(defaultValue = "10") Integer limit) {

        log.info("获取热搜词: limit={}", limit);
        List<String> hot = mallSearchService.getHotKeywords(limit);
        return Result.success(hot);
    }

    /**
     * 搜索联想词
     */
    @Operation(summary = "搜索联想词", description = "根据输入前缀返回联想关键词")
    @GetMapping("/suggest")
    public Result<List<String>> suggest(
            @Parameter(description = "输入前缀", required = true) @RequestParam String prefix,
            @Parameter(description = "返回条数", example = "5") @RequestParam(defaultValue = "5") Integer limit) {

        log.info("获取联想词: prefix={}", prefix);
        List<String> suggestions = mallSearchService.getSuggest(prefix, limit);
        return Result.success(suggestions);
    }
}
