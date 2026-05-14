package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.inventory.entity.StockAlertLog;
import com.platform.module.inventory.entity.StockAlertNotification;
import com.platform.module.inventory.mapper.StockAlertNotificationMapper;
import com.platform.module.inventory.service.StockAlertLogService;
import com.platform.module.inventory.service.StockAlertNotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 库存预警通知ServiceImpl
 *
 * @author platform
 * @since 2026-02-12
 */
@Slf4j
@Service
public class StockAlertNotificationServiceImpl extends ServiceImpl<StockAlertNotificationMapper, StockAlertNotification>
        implements StockAlertNotificationService {

    @Lazy
    @Resource
    private StockAlertLogService alertLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int sendNotification(Long alertLogId, String notifyChannels, List<Long> receiverIds) {
        log.info("Sending notifications for alert log {}", alertLogId);
        
        StockAlertLog alertLog = alertLogService.getById(alertLogId);
        if (alertLog == null) {
            log.error("Alert log not found: {}", alertLogId);
            return 0;
        }
        
        String[] channels = notifyChannels.split(",");
        int successCount = 0;
        
        for (Long receiverId : receiverIds) {
            for (String channel : channels) {
                channel = channel.trim().toUpperCase();
                
                StockAlertNotification notification = new StockAlertNotification();
                notification.setAlertLogId(alertLogId);
                notification.setRuleId(alertLog.getRuleId());
                notification.setNotifyChannel(channel);
                notification.setReceiverId(receiverId);
                notification.setReceiverName("User " + receiverId); // 实际应查询用户信息
                notification.setReceiverAddress(getReceiverAddress(receiverId, channel));
                notification.setNotifyTitle(generateNotifyTitle(alertLog));
                notification.setNotifyContent(generateNotifyContent(alertLog));
                notification.setSendStatus("PENDING");
                notification.setRetryCount(0);
                notification.setReadStatus(0);
                notification.setPriority(alertLog.getAlertLevel());
                notification.setExpireTime(LocalDateTime.now().plusDays(7)); // 7天后过期
                notification.setArchived(0);
                
                if (this.save(notification)) {
                    // 模拟发送通知
                    boolean sent = sendNotificationByChannel(notification, channel);
                    if (sent) {
                        notification.setSendStatus("SUCCESS");
                        notification.setSendTime(LocalDateTime.now());
                        successCount++;
                    } else {
                        notification.setSendStatus("FAILED");
                        notification.setFailReason("Send failed");
                    }
                    this.updateById(notification);
                }
            }
        }
        
        log.info("Sent {} notifications for alert log {}", successCount, alertLogId);
        return successCount;
    }

    /**
     * 获取接收地址
     */
    private String getReceiverAddress(Long receiverId, String channel) {
        switch (channel) {
            case "EMAIL":
                return "user" + receiverId + "@example.com";
            case "SMS":
                return "138****" + receiverId % 10000;
            case "SYSTEM":
                return String.valueOf(receiverId);
            default:
                return "";
        }
    }

    /**
     * 生成通知标题
     */
    private String generateNotifyTitle(StockAlertLog alertLog) {
        return String.format("[%s] Stock Alert for Product %d",
                alertLog.getAlertLevel(), alertLog.getProductId());
    }

    /**
     * 生成通知内容
     */
    private String generateNotifyContent(StockAlertLog alertLog) {
        return String.format("Product: %s\nWarehouse: %s\nCurrent Stock: %d\nAlert Message: %s\nTime: %s",
                alertLog.getProductName(),
                alertLog.getWarehouseName(),
                alertLog.getCurrentStock(),
                alertLog.getAlertMessage(),
                alertLog.getAlertTime());
    }

    /**
     * 模拟发送通知
     */
    private boolean sendNotificationByChannel(StockAlertNotification notification, String channel) {
        log.info("Sending {} notification to {}", channel, notification.getReceiverAddress());
        
        // 模拟发送（实际应调用邮件/短信服务）
        switch (channel) {
            case "EMAIL":
                log.info("Email sent to: {}", notification.getReceiverAddress());
                return true;
            case "SMS":
                log.info("SMS sent to: {}", notification.getReceiverAddress());
                return true;
            case "SYSTEM":
                log.info("System message sent to user: {}", notification.getReceiverId());
                return true;
            default:
                return false;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resendNotification(Long id) {
        log.info("Resending notification {}", id);
        
        StockAlertNotification notification = this.getById(id);
        if (notification == null) {
            log.error("Notification not found: {}", id);
            return false;
        }
        
        notification.setRetryCount(notification.getRetryCount() + 1);
        notification.setSendStatus("SENDING");
        
        boolean sent = sendNotificationByChannel(notification, notification.getNotifyChannel());
        if (sent) {
            notification.setSendStatus("SUCCESS");
            notification.setSendTime(LocalDateTime.now());
        } else {
            notification.setSendStatus("FAILED");
            notification.setFailReason("Resend failed");
        }
        
        return this.updateById(notification);
    }

    @Override
    public IPage<StockAlertNotification> listMyNotifications(Page<StockAlertNotification> page, Long receiverId,
                                                              Integer readStatus, String priority) {
        LambdaQueryWrapper<StockAlertNotification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockAlertNotification::getReceiverId, receiverId);
        
        if (readStatus != null) {
            wrapper.eq(StockAlertNotification::getReadStatus, readStatus);
        }
        if (priority != null && !priority.isEmpty()) {
            wrapper.eq(StockAlertNotification::getPriority, priority);
        }
        
        wrapper.eq(StockAlertNotification::getArchived, 0);
        wrapper.orderByDesc(StockAlertNotification::getCreateTime);
        
        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAsRead(Long id) {
        log.info("Marking notification {} as read", id);
        
        StockAlertNotification notification = this.getById(id);
        if (notification == null) {
            log.error("Notification not found: {}", id);
            return false;
        }
        
        notification.setReadStatus(1);
        notification.setReadTime(LocalDateTime.now());
        
        return this.updateById(notification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchMarkAsRead(List<Long> ids) {
        log.info("Batch marking {} notifications as read", ids.size());
        
        int count = 0;
        for (Long id : ids) {
            if (markAsRead(id)) {
                count++;
            }
        }
        
        return count;
    }

    @Override
    public Map<String, Object> getNotificationStatistics(Long receiverId) {
        Map<String, Object> stats = new HashMap<>();
        
        LambdaQueryWrapper<StockAlertNotification> baseWrapper = new LambdaQueryWrapper<>();
        baseWrapper.eq(StockAlertNotification::getReceiverId, receiverId);
        baseWrapper.eq(StockAlertNotification::getArchived, 0);
        
        // 总数
        long total = this.count(baseWrapper);
        stats.put("total", total);
        
        // 未读数
        LambdaQueryWrapper<StockAlertNotification> unreadWrapper = new LambdaQueryWrapper<>();
        unreadWrapper.eq(StockAlertNotification::getReceiverId, receiverId);
        unreadWrapper.eq(StockAlertNotification::getReadStatus, 0);
        unreadWrapper.eq(StockAlertNotification::getArchived, 0);
        long unread = this.count(unreadWrapper);
        stats.put("unread", unread);
        
        // 今日新增
        LambdaQueryWrapper<StockAlertNotification> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.eq(StockAlertNotification::getReceiverId, receiverId);
        todayWrapper.ge(StockAlertNotification::getCreateTime,
                LocalDateTime.now().withHour(0).withMinute(0).withSecond(0));
        todayWrapper.eq(StockAlertNotification::getArchived, 0);
        long today = this.count(todayWrapper);
        stats.put("today", today);
        
        // 紧急通知数
        LambdaQueryWrapper<StockAlertNotification> urgentWrapper = new LambdaQueryWrapper<>();
        urgentWrapper.eq(StockAlertNotification::getReceiverId, receiverId);
        urgentWrapper.eq(StockAlertNotification::getPriority, "URGENT");
        urgentWrapper.eq(StockAlertNotification::getReadStatus, 0);
        urgentWrapper.eq(StockAlertNotification::getArchived, 0);
        long urgent = this.count(urgentWrapper);
        stats.put("urgent", urgent);
        
        return stats;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int archiveExpiredNotifications() {
        log.info("Archiving expired notifications");
        
        LambdaQueryWrapper<StockAlertNotification> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(StockAlertNotification::getExpireTime, LocalDateTime.now());
        wrapper.eq(StockAlertNotification::getArchived, 0);
        
        List<StockAlertNotification> expiredNotifications = this.list(wrapper);
        
        int count = 0;
        for (StockAlertNotification notification : expiredNotifications) {
            notification.setArchived(1);
            if (this.updateById(notification)) {
                count++;
            }
        }
        
        log.info("Archived {} expired notifications", count);
        return count;
    }

    @Override
    public List<StockAlertNotification> listFailedNotifications(Integer limit) {
        LambdaQueryWrapper<StockAlertNotification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StockAlertNotification::getSendStatus, "FAILED");
        wrapper.orderByAsc(StockAlertNotification::getRetryCount);
        wrapper.orderByDesc(StockAlertNotification::getCreateTime);
        wrapper.last("LIMIT " + (limit != null ? limit : 10));
        
        return this.list(wrapper);
    }
}
