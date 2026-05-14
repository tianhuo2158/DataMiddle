package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.MallOrder;
import com.platform.module.mall.entity.SeckillActivity;
import com.platform.module.mall.service.MallOrderService;
import com.platform.module.mall.service.SeckillActivityService;
import com.platform.module.mall.service.ActivityProductService;
import com.platform.module.mall.service.SeckillRedisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 秒杀活动 Controller
 */
@Slf4j
@RestController
@RequestMapping("/mall/seckill")
@Tag(name = "秒杀活动管理", description = "秒杀场次创建、查询、结束")
public class SeckillActivityController {

    @Autowired
    private SeckillActivityService seckillActivityService;

    @Autowired
    private SeckillRedisService seckillRedisService;

    @Autowired
    private ActivityProductService activityProductService;

    @Autowired
    private MallOrderService mallOrderService;

    @GetMapping("/active")
    @Operation(summary = "查询进行中的秒杀场次（前端用）")
    public Result<List<SeckillActivity>> getActive() {
        try {
            List<SeckillActivity> data = seckillActivityService.getActiveSeckills();
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("查询秒杀场次失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/upcoming")
    @Operation(summary = "查询即将开始的秒杀（24小时内）")
    public Result<List<SeckillActivity>> getUpcoming() {
        try {
            List<SeckillActivity> data = seckillActivityService.getUpcomingSeckills();
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("查询即将开始秒杀失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询秒杀列表（管理端）")
    public Result<IPage<SeckillActivity>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            IPage<SeckillActivity> data = seckillActivityService.pageSeckills(pageNum, pageSize);
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("分页查询秒杀失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询秒杀详情")
    public Result<SeckillActivity> getById(@PathVariable Long id) {
        try {
            SeckillActivity data = seckillActivityService.getById(id);
            if (data == null) return Result.fail("秒杀场次不存在");
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("查询秒杀详情失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/create")
    @Operation(summary = "创建秒杀场次")
    public Result<SeckillActivity> create(@RequestBody SeckillActivity seckill) {
        try {
            SeckillActivity result = seckillActivityService.createSeckill(seckill);
            return Result.success("创建成功", result);
        } catch (Exception e) {
            log.error("创建秒杀失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新秒杀场次")
    public Result<Void> update(@RequestBody SeckillActivity seckill) {
        try {
            seckillActivityService.updateById(seckill);
            return Result.success("更新成功", null);
        } catch (Exception e) {
            log.error("更新秒杀失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PutMapping("/{id}/activate")
    @Operation(summary = "激活秒杀场次（UPCOMING->ACTIVE，初始化Redis库存）")
    public Result<Void> activate(@PathVariable Long id) {
        try {
            seckillActivityService.activateSeckill(id);
            return Result.success("激活成功", null);
        } catch (Exception e) {
            log.error("激活秒杀失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @PutMapping("/{id}/end")
    @Operation(summary = "结束秒杀场次")
    public Result<Void> end(@PathVariable Long id) {
        try {
            seckillActivityService.endSeckill(id);
            return Result.success("已结束", null);
        } catch (Exception e) {
            log.error("结束秒杀失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除秒杀场次")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            seckillActivityService.removeById(id);
            return Result.success("删除成功", null);
        } catch (Exception e) {
            log.error("删除秒杀失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/{activityId}/products")
    @Operation(summary = "查询秒杀活动商品列表")
    public Result<List<?>> getProducts(@PathVariable Long activityId) {
        try {
            List<?> data = activityProductService.getByActivityId(activityId);
            return Result.success("查询成功", data);
        } catch (Exception e) {
            log.error("查询秒杀商品失败", e);
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/{activityId}/stock/{productId}")
    @Operation(summary = "查询秒杀商品实时库存（Redis优先，降级DB）")
    public Result<Integer> getStock(@PathVariable Long activityId, @PathVariable Long productId) {
        // Try Redis first
        try {
            int stock = seckillRedisService.getStock(activityId, productId);
            if (stock >= 0) {
                return Result.success("查询成功(Redis)", stock);
            }
        } catch (Exception redisEx) {
            log.warn("[SeckillStock] Redis unavailable, falling back to DB. activityId={}, productId={}: {}",
                    activityId, productId, redisEx.getMessage());
        }
        // Fallback: compute from DB (activity_stock - sold_count)
        try {
            com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.platform.module.mall.entity.ActivityProduct> wrapper =
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
            wrapper.eq(com.platform.module.mall.entity.ActivityProduct::getActivityId, activityId)
                   .eq(com.platform.module.mall.entity.ActivityProduct::getProductId, productId)
                   .orderByAsc(com.platform.module.mall.entity.ActivityProduct::getId)
                   .last("LIMIT 1");
            com.platform.module.mall.entity.ActivityProduct ap = activityProductService.getOne(wrapper);
            if (ap == null) return Result.fail("秒杀商品不存在");
            int remaining = (ap.getActivityStock() != null ? ap.getActivityStock() : 0)
                          - (ap.getSoldCount() != null ? ap.getSoldCount() : 0);
            return Result.success("查询成功(DB-fallback)", Math.max(0, remaining));
        } catch (Exception dbEx) {
            log.error("查询秒杀库存失败(DB)", dbEx);
            return Result.fail("查询库存失败: " + dbEx.getMessage());
        }
    }

    /**
     * 秒杀下单接口（防超卖核心入口）
     * 前端传 activityId + productId + quantity + 收货地址，
     * 后端通过 @RequestAttribute 获取 userId（由 JWT 拦截器注入，防伪造）。
     *
     * 注意：测试环境需要先调用 /test/login?userId=xxx 获取 Token，
     *       然后在 Header 中携带 Authorization: Bearer {token}
     */
    @PostMapping("/order")
    @Operation(summary = "秒杀下单（防超卖核心入口）")
    public Result<MallOrder> placeOrder(
            @RequestBody Map<String, Object> req,
            @RequestAttribute("userId") Long userId) {
        try {
            Long activityId = Long.parseLong(req.get("activityId").toString());
            Long productId = Long.parseLong(req.get("productId").toString());
            Integer quantity = req.containsKey("quantity")
                    ? Integer.parseInt(req.get("quantity").toString()) : 1;
            @SuppressWarnings("unchecked")
            Map<String, String> addressInfo = req.containsKey("addressInfo")
                    ? (Map<String, String>) req.get("addressInfo") : null;
            String remark = req.containsKey("remark") ? String.valueOf(req.get("remark")) : null;

            MallOrder order = mallOrderService.createSeckillOrder(
                    userId, activityId, productId, quantity, addressInfo, remark);
            return Result.success("下单成功", order);
        } catch (RuntimeException e) {
            log.warn("[SeckillOrder] Order rejected: userId={}, reason={}", userId, e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("[SeckillOrder] Unexpected error", e);
            return Result.fail("系统繁忙，请稍后重试");
        }
    }

    /**
     * 秒杀下单接口（测试用，无需认证，直接传 userId）
     * DEV/TEST ONLY: 生产环境应通过安全配置屏蔽此接口。
     */
    @PostMapping("/order-test")
    @Operation(summary = "[TEST] 秒杀下单（无需认证）")
    public Result<MallOrder> placeOrderTest(@RequestBody Map<String, Object> req) {
        try {
            Long activityId = Long.parseLong(req.get("activityId").toString());
            Long productId = Long.parseLong(req.get("productId").toString());
            Long userId = req.containsKey("userId") ? Long.parseLong(req.get("userId").toString()) : 1L;
            Integer quantity = req.containsKey("quantity")
                    ? Integer.parseInt(req.get("quantity").toString()) : 1;
            @SuppressWarnings("unchecked")
            Map<String, String> addressInfo = req.containsKey("addressInfo")
                    ? (Map<String, String>) req.get("addressInfo") : null;
            String remark = req.containsKey("remark") ? String.valueOf(req.get("remark")) : null;

            MallOrder order = mallOrderService.createSeckillOrder(
                    userId, activityId, productId, quantity, addressInfo, remark);
            return Result.success("下单成功", order);
        } catch (RuntimeException e) {
            log.warn("[SeckillOrderTest] Order rejected: reason={}", e.getMessage());
            return Result.fail(e.getMessage());
        } catch (Exception e) {
            log.error("[SeckillOrderTest] Unexpected error", e);
            return Result.fail("系统繁忙，请稍后重试");
        }
    }

    /**
     * DEV/TEST ONLY: directly call deductStock without JWT auth.
     * Used by A1 concurrency test to verify oversell prevention.
     * DO NOT expose in production (exclude via security config in prod profile).
     */
    @PostMapping("/deduct-test")
    @Operation(summary = "[TEST] 直接扣减秒杀库存（无需认证，仅测试用）")
    public Result<String> deductTest(
            @RequestParam Long activityId,
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") Long userId,
            @RequestParam(defaultValue = "1") int quantity) {
        try {
            activityProductService.deductStock(activityId, productId, userId, quantity);
            return Result.success("OK", "deducted");
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }
}
