package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.PosOrder;
import com.platform.module.mall.service.IPosOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * POS门店集成 Controller
 */
@Slf4j
@RestController
@RequestMapping("/integration/pos")
@RequiredArgsConstructor
@Tag(name = "POS门店集成", description = "POS订单推送、核销码校验、门店统计")
public class PosOrderController {

    private final IPosOrderService posOrderService;

    /**
     * POS订单推送（POS系统主动调用）
     * 请求体示例：
     * {
     *   "posOrderNo": "POS2026062012345",
     *   "phone": "13812345678",
     *   "cardNo": "CARD001",
     *   "storeId": 1,
     *   "storeName": "旗舰店",
     *   "cashierId": "C001",
     *   "originalAmount": 258.00,
     *   "payAmount": 208.00,
     *   "payMethod": "WECHAT",
     *   "couponCode": "CPN20260001",
     *   "items": [{"productId":1,"productName":"牛肉","qty":2,"price":129.00}]
     * }
     */
    @Operation(summary = "POS订单推送", description = "POS系统调用此接口推送门店订单，自动识别会员身份、核销券、发放积分")
    @PostMapping("/order/push")
    public Result<Map<String, Object>> pushOrder(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = posOrderService.pushPosOrder(request);
        return Result.success(result);
    }

    /**
     * 核销码校验（POS扫码时调用）
     */
    @Operation(summary = "核销码校验", description = "POS扫描优惠券码，返回券的有效性和优惠信息")
    @GetMapping("/coupon/verify")
    public Result<Map<String, Object>> verifyCoupon(
            @RequestParam String couponCode,
            @RequestParam(required = false) Long storeId) {
        Map<String, Object> result = posOrderService.verifyCouponCode(couponCode, storeId);
        return Result.success(result);
    }

    /**
     * 门店订单分页查询（后台管理）
     */
    @Operation(summary = "门店订单分页查询")
    @GetMapping("/order/page")
    public Result<Page<PosOrder>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) String status) {
        return Result.success(posOrderService.pageByStore(current, size, storeId, status));
    }

    /**
     * 会员POS消费记录
     */
    @Operation(summary = "查询会员POS消费记录")
    @GetMapping("/order/member/{memberId}")
    public Result<List<PosOrder>> memberOrders(@PathVariable Long memberId) {
        return Result.success(posOrderService.getMemberPosOrders(memberId));
    }

    /**
     * POS订单退款
     */
    @Operation(summary = "POS订单退款")
    @PostMapping("/order/refund")
    public Result<Void> refund(@RequestBody Map<String, String> req) {
        posOrderService.refundPosOrder(req.get("posOrderNo"), req.get("reason"));
        return Result.success();
    }

    /**
     * 门店销售汇总统计
     */
    @Operation(summary = "门店销售汇总统计")
    @GetMapping("/store/summary")
    public Result<Map<String, Object>> storeSummary(
            @RequestParam Long storeId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        return Result.success(posOrderService.getStoreSummary(storeId, startDate, endDate));
    }
}
