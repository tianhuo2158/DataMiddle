package com.platform.module.scheduler.service;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 企业微信告警服务
 * 
 * @author platform
 * @since 2026-01-11
 */
@Slf4j
@Service
public class WeChatAlertService {
    
    @Value("${wechat.webhook.url:}")
    private String webhookUrl;
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 发送文本消息
     */
    public void sendTextMessage(String content) {
        if (webhookUrl == null || webhookUrl.isEmpty()) {
            log.warn("企业微信Webhook未配置,跳过告警");
            return;
        }
        
        try {
            Map<String, Object> message = new HashMap<>();
            message.put("msgtype", "text");
            
            Map<String, String> text = new HashMap<>();
            text.put("content", content);
            message.put("text", text);
            
            String response = HttpUtil.post(webhookUrl, JSON.toJSONString(message));
            log.debug("发送企业微信告警成功: {}", response);
        } catch (Exception e) {
            log.error("发送企业微信告警失败: {}", content, e);
        }
    }
    
    /**
     * 发送Markdown消息
     */
    public void sendMarkdownMessage(String content) {
        if (webhookUrl == null || webhookUrl.isEmpty()) {
            log.warn("企业微信Webhook未配置,跳过告警");
            return;
        }
        
        try {
            Map<String, Object> message = new HashMap<>();
            message.put("msgtype", "markdown");
            
            Map<String, String> markdown = new HashMap<>();
            markdown.put("content", content);
            message.put("markdown", markdown);
            
            String response = HttpUtil.post(webhookUrl, JSON.toJSONString(message));
            log.debug("发送企业微信告警成功: {}", response);
        } catch (Exception e) {
            log.error("发送企业微信告警失败: {}", content, e);
        }
    }
    
    /**
     * 死信队列告警
     */
    public void alertDeadLetterQueue(String messageId, String body, String reason) {
        String content = String.format(
                "【死信队列告警】\n" +
                "时间: %s\n" +
                "消息ID: %s\n" +
                "失败原因: %s\n" +
                "消息内容: %s",
                LocalDateTime.now().format(FORMATTER),
                messageId,
                reason,
                body
        );
        
        sendTextMessage(content);
        log.info("发送死信队列告警: messageId={}", messageId);
    }
    
    /**
     * 队列堆积告警
     */
    public void alertQueueBacklog(String queueName, int messageCount, int threshold) {
        String content = String.format(
                "【队列堆积告警】⚠️\n" +
                "时间: %s\n" +
                "队列名称: %s\n" +
                "堆积消息数: %d\n" +
                "告警阈值: %d\n" +
                "建议: 请及时处理堆积消息",
                LocalDateTime.now().format(FORMATTER),
                queueName,
                messageCount,
                threshold
        );
        
        sendTextMessage(content);
        log.warn("发送队列堆积告警: queue={}, count={}", queueName, messageCount);
    }
    
    /**
     * 消费者宕机告警
     */
    public void alertConsumerDown(String queueName) {
        String content = String.format(
                "【消费者宕机告警】🔴\n" +
                "时间: %s\n" +
                "队列名称: %s\n" +
                "状态: 无可用消费者\n" +
                "建议: 请检查消费者服务状态",
                LocalDateTime.now().format(FORMATTER),
                queueName
        );
        
        sendTextMessage(content);
        log.error("发送消费者宕机告警: queue={}", queueName);
    }
    
    /**
     * 库存不足告警
     */
    public void alertLowStock(String productCode, String productName, int stock, int safetyStock) {
        String content = String.format(
                "【库存不足告警】⚠️\n" +
                "时间: %s\n" +
                "商品编码: %s\n" +
                "商品名称: %s\n" +
                "当前库存: %d\n" +
                "安全库存: %d\n" +
                "建议: 请及时补货",
                LocalDateTime.now().format(FORMATTER),
                productCode,
                productName,
                stock,
                safetyStock
        );
        
        sendTextMessage(content);
        log.warn("发送库存不足告警: productCode={}, stock={}", productCode, stock);
    }
    
    /**
     * 系统异常告警
     */
    public void alertSystemError(String module, String errorMessage) {
        String content = String.format(
                "【系统异常告警】🔴\n" +
                "时间: %s\n" +
                "模块: %s\n" +
                "错误信息: %s\n" +
                "建议: 请及时排查系统问题",
                LocalDateTime.now().format(FORMATTER),
                module,
                errorMessage
        );
        
        sendTextMessage(content);
        log.error("发送系统异常告警: module={}, error={}", module, errorMessage);
    }
    
    /**
     * 数据同步失败告警
     */
    public void alertSyncFailed(String syncType, String target, String reason) {
        String content = String.format(
                "【数据同步失败】⚠️\n" +
                "时间: %s\n" +
                "同步类型: %s\n" +
                "目标系统: %s\n" +
                "失败原因: %s\n" +
                "建议: 请检查目标系统连接",
                LocalDateTime.now().format(FORMATTER),
                syncType,
                target,
                reason
        );
        
        sendTextMessage(content);
        log.error("发送数据同步失败告警: type={}, target={}", syncType, target);
    }
}
