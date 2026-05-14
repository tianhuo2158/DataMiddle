package com.platform.module.inventory.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.inventory.entity.StockAlertNotification;
import com.platform.module.inventory.service.StockAlertNotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 库存预警通知Controller
 *
 * @author platform
 * @since 2026-02-12
 */
@Slf4j
@RestController
@RequestMapping("/inventory/alert-notify")
@Tag(name = "Stock Alert Notification", description = "库存预警通知管理")
public class StockAlertNotificationController {

    @Resource
    private StockAlertNotificationService notificationService;

    @PostMapping("/send")
    @Operation(summary = "发送预警通知")
    public Result<Integer> sendNotification(
            @RequestParam Long alertLogId,
            @RequestParam String notifyChannels,
            @RequestBody List<Long> receiverIds) {
        log.info("Sending notifications for alert log: {}, channels: {}, receivers: {}",
                alertLogId, notifyChannels, receiverIds);
        int count = notificationService.sendNotification(alertLogId, notifyChannels, receiverIds);
        return Result.success("Notifications sent successfully", count);
    }

    @PostMapping("/{id}/resend")
    @Operation(summary = "重发失败的通知")
    public Result<Void> resendNotification(@PathVariable Long id) {
        log.info("Resending notification: {}", id);
        boolean success = notificationService.resendNotification(id);
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Notification resent successfully");
            return result;
        }
        return Result.fail("Failed to resend notification");
    }

    @GetMapping("/my")
    @Operation(summary = "查询我的通知列表")
    public Result<IPage<StockAlertNotification>> listMyNotifications(
            @RequestParam Long receiverId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer readStatus,
            @RequestParam(required = false) String priority) {
        log.info("Querying notifications for receiver: {}, page: {}, size: {}, readStatus: {}, priority: {}",
                receiverId, pageNum, pageSize, readStatus, priority);
        
        Page<StockAlertNotification> page = new Page<>(pageNum, pageSize);
        IPage<StockAlertNotification> result = notificationService.listMyNotifications(page, receiverId,
                readStatus, priority);
        return Result.success("Query successful", result);
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "标记通知为已读")
    public Result<Void> markAsRead(@PathVariable Long id) {
        log.info("Marking notification as read: {}", id);
        boolean success = notificationService.markAsRead(id);
        if (success) {
            Result<Void> result = Result.success();
            result.setMessage("Notification marked as read");
            return result;
        }
        return Result.fail("Failed to mark notification as read");
    }

    @PostMapping("/batch-read")
    @Operation(summary = "批量标记通知为已读")
    public Result<Integer> batchMarkAsRead(@RequestBody List<Long> ids) {
        log.info("Batch marking {} notifications as read", ids.size());
        int count = notificationService.batchMarkAsRead(ids);
        return Result.success("Notifications marked as read successfully", count);
    }

    @GetMapping("/stats")
    @Operation(summary = "查询通知统计信息")
    public Result<Map<String, Object>> getStatistics(@RequestParam Long receiverId) {
        log.info("Querying notification statistics for receiver: {}", receiverId);
        Map<String, Object> stats = notificationService.getNotificationStatistics(receiverId);
        return Result.success("Query successful", stats);
    }

    @PostMapping("/archive-expired")
    @Operation(summary = "归档过期通知")
    public Result<Integer> archiveExpiredNotifications() {
        log.info("Archiving expired notifications");
        int count = notificationService.archiveExpiredNotifications();
        return Result.success("Expired notifications archived successfully", count);
    }

    @GetMapping("/failed")
    @Operation(summary = "查询发送失败的通知")
    public Result<List<StockAlertNotification>> listFailedNotifications(
            @RequestParam(defaultValue = "10") Integer limit) {
        log.info("Querying failed notifications, limit: {}", limit);
        List<StockAlertNotification> notifications = notificationService.listFailedNotifications(limit);
        return Result.success("Query successful", notifications);
    }
}
