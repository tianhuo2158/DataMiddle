package com.platform.module.sales.controller;

import com.platform.common.result.Result;
import com.platform.module.sales.entity.SalesDelivery;
import com.platform.module.sales.service.SalesDeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 销售发货管理Controller
 *
 * @author platform
 * @since 2026-02-10
 */
@RestController
@RequestMapping("/sales/delivery")
@Tag(name = "销售发货管理", description = "Sales Delivery Management")
public class SalesDeliveryController {

    @Resource
    private SalesDeliveryService deliveryService;

    /**
     * 根据出库单创建发货单
     */
    @PostMapping("/create-from-outbound")
    @Operation(summary = "根据出库单创建发货单", description = "Create delivery from outbound order")
    public Result<Long> createFromOutbound(@RequestParam Long outboundId) {
        try {
            Long deliveryId = deliveryService.createFromOutbound(outboundId);
            return Result.success("Delivery created successfully", deliveryId);
        } catch (Exception e) {
            return Result.fail("Failed to create delivery: " + e.getMessage());
        }
    }

    /**
     * 发货确认（录入物流信息）
     */
    @PostMapping("/confirm-shipment")
    @Operation(summary = "发货确认", description = "Confirm shipment with logistics info")
    public Result<Void> confirmShipment(@RequestBody Map<String, Object> params) {
        try {
            Long deliveryId = Long.valueOf(params.get("deliveryId").toString());
            String logisticsCompany = (String) params.get("logisticsCompany");
            String logisticsNo = (String) params.get("logisticsNo");
            String logisticsCode = (String) params.get("logisticsCode");

            boolean success = deliveryService.confirmShipment(deliveryId, logisticsCompany, logisticsNo, logisticsCode);
            
            if (success) {
                Result<Void> result = Result.success();
                result.setMessage("Shipment confirmed successfully");
                return result;
            } else {
                return Result.fail("Failed to confirm shipment");
            }
        } catch (Exception e) {
            return Result.fail("Error confirming shipment: " + e.getMessage());
        }
    }

    /**
     * 签收确认
     */
    @PostMapping("/confirm-receive")
    @Operation(summary = "签收确认", description = "Confirm receipt")
    public Result<Void> confirmReceive(@RequestBody Map<String, Object> params) {
        try {
            Long deliveryId = Long.valueOf(params.get("deliveryId").toString());
            String confirmUser = params.getOrDefault("confirmUser", "system").toString();

            boolean success = deliveryService.confirmReceive(deliveryId, confirmUser);
            
            if (success) {
                Result<Void> result = Result.success();
                result.setMessage("Receipt confirmed successfully");
                return result;
            } else {
                return Result.fail("Failed to confirm receipt");
            }
        } catch (Exception e) {
            return Result.fail("Error confirming receipt: " + e.getMessage());
        }
    }

    /**
     * 根据订单ID查询发货单列表
     */
    @GetMapping("/list-by-order")
    @Operation(summary = "根据订单ID查询发货单", description = "List deliveries by order ID")
    public Result<List<SalesDelivery>> listByOrderId(@RequestParam Long orderId) {
        try {
            List<SalesDelivery> deliveries = deliveryService.listByOrderId(orderId);
            return Result.success("Query successful", deliveries);
        } catch (Exception e) {
            return Result.fail("Failed to query deliveries: " + e.getMessage());
        }
    }

    /**
     * 获取发货单详情
     */
    @GetMapping("/detail/{id}")
    @Operation(summary = "获取发货单详情", description = "Get delivery detail")
    public Result<Map<String, Object>> getDetail(@PathVariable Long id) {
        try {
            Map<String, Object> detail = deliveryService.getDeliveryDetail(id);
            return Result.success("Query successful", detail);
        } catch (Exception e) {
            return Result.fail("Failed to get delivery detail: " + e.getMessage());
        }
    }

    /**
     * 取消发货单
     */
    @PostMapping("/cancel/{id}")
    @Operation(summary = "取消发货单", description = "Cancel delivery")
    public Result<Void> cancelDelivery(@PathVariable Long id) {
        try {
            boolean success = deliveryService.cancelDelivery(id);
            
            if (success) {
                Result<Void> result = Result.success();
                result.setMessage("Delivery cancelled successfully");
                return result;
            } else {
                return Result.fail("Failed to cancel delivery");
            }
        } catch (Exception e) {
            return Result.fail("Error cancelling delivery: " + e.getMessage());
        }
    }

    /**
     * 查询所有发货单
     */
    @GetMapping("/list")
    @Operation(summary = "查询所有发货单", description = "List all deliveries")
    public Result<List<SalesDelivery>> list() {
        try {
            List<SalesDelivery> deliveries = deliveryService.list();
            return Result.success("Query successful", deliveries);
        } catch (Exception e) {
            return Result.fail("Failed to query deliveries: " + e.getMessage());
        }
    }
}
