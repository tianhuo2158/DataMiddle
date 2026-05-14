package com.platform.module.event.listener;

import com.platform.module.event.config.RabbitMQConfig;
import com.platform.module.scheduler.service.WeChatAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 死信队列监听器
 * 用于处理消息处理失败的情况
 * 
 * @author platform
 * @since 2026-01-11
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
public class DeadLetterQueueListener {
    
    @Autowired(required = false)
    private WeChatAlertService weChatAlertService;
    
    /**
     * 监听死信队列
     */
    @RabbitListener(queues = RabbitMQConfig.DLX_QUEUE)
    public void handleDeadLetter(Message message) {
        try {
            String messageId = message.getMessageProperties().getMessageId();
            String body = new String(message.getBody());
            
            log.error("收到死信消息: messageId={}, body={}, headers={}", 
                    messageId,
                    body,
                    message.getMessageProperties().getHeaders());
            
            // 获取失败原因
            String reason = (String) message.getMessageProperties().getHeaders().get("x-exception-message");
            Integer retryCount = (Integer) message.getMessageProperties().getHeaders().get("x-retry-count");
            
            log.error("消息处理失败 - 原因: {}, 重试次数: {}", reason, retryCount);
            
            // 发送企业微信告警
            if (weChatAlertService != null) {
                weChatAlertService.alertDeadLetterQueue(messageId, body, reason);
            }
            
            // TODO: 这里可以进行以下处理：
            // 1. 记录到失败日志表（用于后续人工处理）
            // 2. 根据消息类型进行特殊处理
            // 3. 将重要消息转发到人工处理队列
            
        } catch (Exception e) {
            log.error("处理死信消息失败", e);
        }
    }
}
