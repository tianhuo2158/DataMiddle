package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.dto.PaymentCallbackRequest;
import com.platform.module.mall.dto.PaymentCreateRequest;
import com.platform.module.mall.service.MallPaymentService;
import com.platform.module.mall.vo.PaymentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 支付控制器
 *
 * @author platform
 * @since 2026-02-08
 */
@Slf4j
@RestController
@RequestMapping("/mall/payment")
@Tag(name = "支付管理", description = "支付相关接口")
public class MallPaymentController {

    @Autowired
    private MallPaymentService paymentService;

    @PostMapping("/create")
    @Operation(summary = "创建支付记录")
    public Result<Long> createPayment(@Valid @RequestBody PaymentCreateRequest request) {
        Long paymentId = paymentService.createPayment(request);
        return Result.success("创建成功", paymentId);
    }

    @PostMapping("/callback")
    @Operation(summary = "支付回调")
    public Result<Void> handlePaymentCallback(@Valid @RequestBody PaymentCallbackRequest request) {
        paymentService.handlePaymentCallback(request);
        Result<Void> result = Result.success();
        result.setMessage("处理成功");
        return result;
    }

    @GetMapping("/detail/{paymentId}")
    @Operation(summary = "查询支付记录详情")
    public Result<PaymentVO> getPaymentDetail(@PathVariable @Parameter(description = "支付记录ID") Long paymentId) {
        PaymentVO payment = paymentService.getPaymentDetail(paymentId);
        return Result.success("查询成功", payment);
    }

    @GetMapping("/order/{orderNo}")
    @Operation(summary = "根据订单号查询支付记录")
    public Result<PaymentVO> getPaymentByOrderNo(@PathVariable @Parameter(description = "订单编号") String orderNo) {
        PaymentVO payment = paymentService.getPaymentByOrderNo(orderNo);
        return Result.success("查询成功", payment);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询支付记录")
    public Result<IPage<PaymentVO>> getPaymentPage(
            @RequestParam(defaultValue = "1") @Parameter(description = "当前页") Long current,
            @RequestParam(defaultValue = "10") @Parameter(description = "每页大小") Long size,
            @RequestParam(required = false) @Parameter(description = "订单编号") String orderNo,
            @RequestParam(required = false) @Parameter(description = "支付状态") Integer payStatus,
            @RequestParam @Parameter(description = "用户ID") Long userId) {
        Page<PaymentVO> page = new Page<>(current, size);
        IPage<PaymentVO> result = paymentService.getPaymentPage(page, orderNo, payStatus, userId);
        return Result.success("查询成功", result);
    }

    @PutMapping("/cancel/{paymentId}")
    @Operation(summary = "取消支付")
    public Result<Void> cancelPayment(@PathVariable @Parameter(description = "支付记录ID") Long paymentId,
                                       @RequestParam @Parameter(description = "用户ID") Long userId) {
        paymentService.cancelPayment(paymentId, userId);
        Result<Void> result = Result.success();
        result.setMessage("取消成功");
        return result;
    }
}
