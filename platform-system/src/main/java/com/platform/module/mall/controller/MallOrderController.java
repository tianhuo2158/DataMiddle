package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.MallOrder;
import com.platform.module.mall.entity.GuideStaff;
import com.platform.module.mall.service.MallOrderService;
import com.platform.module.mall.service.GuideStaffService;
import com.platform.module.mall.service.GuideStaffOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 商城订单Controller
 */
@Slf4j
@RestController
@RequestMapping("/mall/order")
@Tag(name = "商城订单管理", description = "订单创建、查询、支付、完成")
public class MallOrderController {
    
    @Autowired
    private MallOrderService mallOrderService;

    @Autowired
    private GuideStaffService guideStaffService;

    @Autowired
    private GuideStaffOrderService guideStaffOrderService;
    
    /**
     * 创建订单
     */
    @PostMapping("/create")
    @Operation(summary = "创建订单")
    public Result<MallOrder> createOrder(@RequestBody Map<String, Object> params,
                                          @RequestAttribute("userId") Long userId,
                                          @RequestAttribute(value = "openid", required = false) String openid) {
        try {
            // 支持两种方式：1) cartItemIds 购物车下单  2) productId+quantity 立即购买
            List<Long> cartItemIds = null;
            Object cartIdsObj = params.get("cartItemIds");
            if (cartIdsObj instanceof List) {
                cartItemIds = ((List<?>) cartIdsObj).stream()
                        .map(id -> Long.valueOf(id.toString()))
                        .collect(java.util.stream.Collectors.toList());
            }

            Long productId = params.get("productId") != null ?
                    Long.valueOf(params.get("productId").toString()) : null;
            Integer quantity = params.get("quantity") != null ?
                    Integer.valueOf(params.get("quantity").toString()) : 1;

            Long userCouponId = params.get("userCouponId") != null ? 
                    Long.valueOf(params.get("userCouponId").toString()) : null;
            Integer usePoints = params.get("usePoints") != null ? 
                    Integer.valueOf(params.get("usePoints").toString()) : null;
            Map<String, String> addressInfo = (Map<String, String>) params.get("addressInfo");
            String remark = params.get("remark") != null ? params.get("remark").toString() : null;
            
            MallOrder order = mallOrderService.createOrder(userId, cartItemIds, productId, quantity,
                    userCouponId, usePoints, addressInfo, remark);

            // 回写 openid 到订单（如果还未设置）
            if (openid != null && order.getOpenid() == null) {
                order.setOpenid(openid);
                mallOrderService.updateById(order);
            }
            
            return Result.success("订单创建成功", order);
        } catch (Exception e) {
            log.error("创建订单失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 查询用户所有订单（不分页）
     */
    @GetMapping("/list")
    @Operation(summary = "查询用户所有订单")
    public Result<List<MallOrder>> listOrders(@RequestParam(required = false) String status,
                                               @RequestAttribute("userId") Long userId) {
        List<MallOrder> list = mallOrderService.listOrders(userId, status);
        return Result.success("查询成功", list);
    }
    
    /**
     * 分页查询订单
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询订单")
    public Result<IPage<MallOrder>> pageQuery(@RequestParam(defaultValue = "1") Long current,
                                                @RequestParam(defaultValue = "10") Long size,
                                                @RequestParam(required = false) String status,
                                                @RequestAttribute("userId") Long userId) {
        IPage<MallOrder> page = mallOrderService.pageQuery(current, size, userId, status);
        return Result.success("查询成功", page);
    }
    
    /**
     * 查询订单详情
     */
    @GetMapping("/detail/{orderNo}")
    @Operation(summary = "查询订单详情")
    public Result<Map<String, Object>> getOrderDetail(@PathVariable String orderNo) {
        try {
            Map<String, Object> detail = mallOrderService.getOrderDetail(orderNo);
            return Result.success("查询成功", detail);
        } catch (Exception e) {
            log.error("查询订单详情失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 取消订单
     */
    @PutMapping("/cancel/{orderNo}")
    @Operation(summary = "取消订单")
    public Result<Void> cancelOrder(@PathVariable String orderNo, 
                                     @RequestParam(required = false) String cancelReason) {
        try {
            boolean success = mallOrderService.cancelOrder(orderNo, cancelReason);
            if (success) {
                return Result.success("订单取消成功", null);
            }
            return Result.fail("订单取消失败");
        } catch (Exception e) {
            log.error("取消订单失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 订单发货（后台操作，PAID → SHIPPED）
     */
    @PutMapping("/ship/{orderNo}")
    @Operation(summary = "订单发货（参数方式）")
    public Result<Void> shipOrder(@PathVariable String orderNo,
                                   @RequestParam(required = false) String logisticsCompany,
                                   @RequestParam(required = false) String logisticsNo) {
        try {
            boolean success = mallOrderService.shipOrder(orderNo, logisticsCompany, logisticsNo);
            if (success) return Result.success("发货成功", null);
            return Result.fail("发货失败");
        } catch (Exception e) {
            log.error("发货失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 订单发货（管理后台请求体方式）
     */
    @PutMapping("/{orderNo}/ship")
    @Operation(summary = "订单发货（RequestBody方式）")
    public Result<Void> shipOrderByBody(@PathVariable String orderNo,
                                         @RequestBody Map<String, String> body) {
        try {
            String company = body.get("logisticsCompany");
            String no = body.get("logisticsNo");
            boolean success = mallOrderService.shipOrder(orderNo, company, no);
            if (success) return Result.success("发货成功", null);
            return Result.fail("发货失败");
        } catch (Exception e) {
            log.error("发货失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 管理后台分页查询所有门店订单（不依赖userId，需要管理员权限）
     */
    @GetMapping("/admin/page")
    @Operation(summary = "管理后台：分页查询所有订单")
    public Result<IPage<MallOrder>> adminPageQuery(
            @RequestParam(defaultValue = "1") Long pageNum,
            @RequestParam(defaultValue = "10") Long pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long storeId) {
        try {
            IPage<MallOrder> page = mallOrderService.adminPageQuery(pageNum, pageSize, orderNo, status, storeId);
            return Result.success("查询成功", page);
        } catch (Exception e) {
            log.error("管理后台查询订单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 确认支付（模拟）
     */
    @PutMapping("/confirm-pay/{orderNo}")
    @Operation(summary = "确认支付")
    public Result<Void> confirmPay(@PathVariable String orderNo) {
        try {
            boolean success = mallOrderService.confirmPay(orderNo);
            if (success) {
                return Result.success("支付成功", null);
            }
            return Result.fail("支付失败");
        } catch (Exception e) {
            log.error("确认支付失败", e);
            return Result.fail(e.getMessage());
        }
    }
    
    /**
     * 完成订单（触发积分奖励）
     */
    @PutMapping("/complete/{orderNo}")
    @Operation(summary = "完成订单")
    public Result<Void> completeOrder(@PathVariable String orderNo) {
        try {
            boolean success = mallOrderService.completeOrder(orderNo);
            if (success) {
                return Result.success("订单完成", null);
            }
            return Result.fail("订单完成失败");
        } catch (Exception e) {
            log.error("完成订单失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 确认收货（用户操作：SHIPPED → COMPLETED，触发积分奖励）
     */
    @PostMapping("/{orderNo}/receive")
    @Operation(summary = "确认收货")
    public Result<Void> receiveOrder(@PathVariable String orderNo,
                                     @RequestAttribute("userId") Long userId) {
        try {
            boolean success = mallOrderService.receiveOrder(orderNo, userId);
            if (success) return Result.success("确认收货成功", null);
            return Result.fail("操作失败");
        } catch (Exception e) {
            log.error("确认收货失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 催发货（用户操作：仅 PAID 状态有效）
     */
    @PostMapping("/{orderNo}/urge")
    @Operation(summary = "催发货")
    public Result<Void> urgeOrder(@PathVariable String orderNo,
                                   @RequestAttribute("userId") Long userId) {
        try {
            boolean success = mallOrderService.urgeOrder(orderNo, userId);
            if (success) return Result.success("已发送催货通知", null);
            return Result.fail("操作失败");
        } catch (Exception e) {
            log.error("催发货失败", e);
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 代客下单：导购员分享商品链接，顾客填写地址后提交
     */
    @PostMapping("/proxy-create")
    @Operation(summary = "代客下单（导购员代客）")
    public Result<MallOrder> proxyCreate(@RequestBody Map<String, Object> params,
                                          @RequestAttribute("userId") Long userId) {
        try {
            Long productId = params.get("productId") != null ?
                    Long.valueOf(params.get("productId").toString()) : null;
            if (productId == null) return Result.fail("商品ID不能为空");

            Integer quantity = params.get("quantity") != null ?
                    Integer.valueOf(params.get("quantity").toString()) : 1;
            String specification = params.get("specification") != null ?
                    params.get("specification").toString() : null;
            String remark = params.get("remark") != null ? params.get("remark").toString() : null;
            Long proxyStaffId = params.get("proxyStaffId") != null ?
                    Long.valueOf(params.get("proxyStaffId").toString()) : null;

            // 构建地址信息
            @SuppressWarnings("unchecked")
            Map<String, String> addressInfo = new java.util.HashMap<>();
            String[] addrFields = {"receiverName", "receiverPhone", "receiverProvince",
                    "receiverCity", "receiverDistrict", "receiverAddress", "address"};
            for (String f : addrFields) {
                if (params.get(f) != null) addressInfo.put(f, params.get(f).toString());
            }

            MallOrder order = mallOrderService.createProxyOrder(
                    userId, productId, quantity, specification, addressInfo, remark, proxyStaffId);

            // 异步记录导购员业绩
            if (proxyStaffId != null) {
                GuideStaff staff = guideStaffService.getById(proxyStaffId);
                String staffName = staff != null ? (staff.getNickname() != null ? staff.getNickname() : staff.getName()) : "";
                guideStaffOrderService.record(proxyStaffId, staffName, order.getOrderNo(),
                        userId, order.getPayAmount());
            }

            return Result.success("下单成功", order);
        } catch (Exception e) {
            log.error("代客下单失败", e);
            return Result.fail(e.getMessage());
        }
    }
}
