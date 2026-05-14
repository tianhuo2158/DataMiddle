package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.dto.PointsExchangeRequest;
import com.platform.module.mall.dto.PointsExchangeVO;
import com.platform.module.mall.dto.PointsProductVO;
import com.platform.module.mall.service.IMallPointsExchangeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 积分兑换Controller
 *
 * @author Platform
 * @date 2026-02-07
 */
@Slf4j
@RestController
@RequestMapping("/mall/points/exchange")
@RequiredArgsConstructor
@Tag(name = "积分兑换管理", description = "积分兑换商品相关接口")
@Validated
public class MallPointsExchangeController {
    
    private final IMallPointsExchangeService exchangeService;
    
    /**
     * 查询积分兑换商品列表
     */
    @GetMapping("/products")
    @Operation(summary = "查询积分兑换商品列表")
    public Result<List<PointsProductVO>> listProducts(
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) userId = 1L; // 测试默认值
        log.info("查询积分兑换商品列表: userId={}", userId);
        List<PointsProductVO> products = exchangeService.listExchangeProducts(userId);
        return Result.success("Query successful", products);
    }
    
    /**
     * 查询积分兑换商品详情
     */
    @GetMapping("/products/{productId}")
    @Operation(summary = "查询积分兑换商品详情")
    public Result<PointsProductVO> getProductDetail(
            @PathVariable Long productId,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) userId = 1L;
        log.info("查询积分兑换商品详情: productId={}, userId={}", productId, userId);
        PointsProductVO product = exchangeService.getExchangeProductDetail(productId, userId);
        return Result.success("Query successful", product);
    }
    
    /**
     * 积分兑换商品
     */
    @PostMapping
    @Operation(summary = "积分兑换商品")
    public Result<String> exchange(
            @RequestBody @Valid PointsExchangeRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) userId = 1L;
        log.info("积分兑换商品: request={}, userId={}", request, userId);
        try {
            String exchangeNo = exchangeService.exchangeProduct(request, userId);
            return Result.success("Exchange successful", exchangeNo);
        } catch (RuntimeException e) {
            log.error("兑换失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 查询我的兑换记录（分页）
     */
    @GetMapping("/my")
    @Operation(summary = "查询我的兑换记录")
    public Result<Page<PointsExchangeVO>> listMyExchanges(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) userId = 1L;
        log.info("查询我的兑换记录: userId={}, status={}, page={}", userId, status, current);
        Page<PointsExchangeVO> page = new Page<>(current, size);
        Page<PointsExchangeVO> result = exchangeService.listMyExchanges(page, userId, status);
        return Result.success("Query successful", result);
    }
    
    /**
     * 查询兑换记录详情
     */
    @GetMapping("/{exchangeId}")
    @Operation(summary = "查询兑换记录详情")
    public Result<PointsExchangeVO> getExchangeDetail(
            @PathVariable Long exchangeId,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) userId = 1L;
        log.info("查询兑换记录详情: exchangeId={}, userId={}", exchangeId, userId);
        try {
            PointsExchangeVO exchange = exchangeService.getExchangeDetail(exchangeId, userId);
            return Result.success("Query successful", exchange);
        } catch (RuntimeException e) {
            log.error("查询失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 取消兑换
     */
    @PostMapping("/{exchangeId}/cancel")
    @Operation(summary = "取消兑换")
    public Result<Void> cancel(
            @PathVariable Long exchangeId,
            @RequestParam(required = false) String reason,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) userId = 1L;
        log.info("取消兑换: exchangeId={}, userId={}, reason={}", exchangeId, userId, reason);
        try {
            exchangeService.cancelExchange(exchangeId, userId, reason);
            return Result.success();
        } catch (RuntimeException e) {
            log.error("取消失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 发货（管理员）
     */
    @PostMapping("/{exchangeId}/deliver")
    @Operation(summary = "发货")
    public Result<Void> deliver(@PathVariable Long exchangeId) {
        log.info("发货: exchangeId={}", exchangeId);
        try {
            exchangeService.deliverExchange(exchangeId);
            return Result.success();
        } catch (RuntimeException e) {
            log.error("发货失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 确认收货
     */
    @PostMapping("/{exchangeId}/confirm")
    @Operation(summary = "确认收货")
    public Result<Void> confirm(
            @PathVariable Long exchangeId,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId == null) userId = 1L;
        log.info("确认收货: exchangeId={}, userId={}", exchangeId, userId);
        try {
            exchangeService.confirmExchange(exchangeId, userId);
            return Result.success();
        } catch (RuntimeException e) {
            log.error("确认失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
}
