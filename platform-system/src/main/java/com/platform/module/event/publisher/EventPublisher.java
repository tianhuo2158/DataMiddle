package com.platform.module.event.publisher;

import cn.hutool.core.lang.UUID;
import com.platform.module.event.config.RabbitMQConfig;
import com.platform.module.event.dto.InventoryChangeEvent;
import com.platform.module.event.dto.MemberDataEvent;
import com.platform.module.event.dto.OrderStatusEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 事件发布器
 * 
 * @author platform
 * @since 2026-01-10
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
public class EventPublisher {
    
    private final RabbitTemplate rabbitTemplate;
    
    /**
     * 发布库存变动事件
     */
    public void publishInventoryChangeEvent(InventoryChangeEvent event) {
        try {
            // 设置事件ID和时间
            if (event.getEventId() == null) {
                event.setEventId(UUID.randomUUID().toString());
            }
            if (event.getEventTime() == null) {
                event.setEventTime(LocalDateTime.now());
            }
            
            // 发送到库存变动队列
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.INVENTORY_EXCHANGE,
                    RabbitMQConfig.INVENTORY_CHANGE_ROUTING_KEY,
                    event
            );
            
            // 发送到库存同步队列（给小程序/POS实时显示）
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.INVENTORY_EXCHANGE,
                    RabbitMQConfig.INVENTORY_SYNC_ROUTING_KEY,
                    event
            );
            
            log.info("发布库存变动事件成功: eventId={}, productCode={}, changeQty={}", 
                    event.getEventId(), event.getProductCode(), event.getChangeQuantity());
        } catch (Exception e) {
            log.error("发布库存变动事件失败: {}", event, e);
        }
    }
    
    /**
     * 发布订单状态变更事件
     */
    public void publishOrderStatusEvent(OrderStatusEvent event) {
        try {
            // 设置事件ID和时间
            if (event.getEventId() == null) {
                event.setEventId(UUID.randomUUID().toString());
            }
            if (event.getEventTime() == null) {
                event.setEventTime(LocalDateTime.now());
            }
            
            // 发送到订单状态队列
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.ORDER_EXCHANGE,
                    RabbitMQConfig.ORDER_STATUS_ROUTING_KEY,
                    event
            );
            
            // 发送到订单回调队列（给OMS）
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.ORDER_EXCHANGE,
                    RabbitMQConfig.ORDER_CALLBACK_ROUTING_KEY,
                    event
            );
            
            log.info("发布订单状态变更事件成功: eventId={}, orderNo={}, status={}->{}", 
                    event.getEventId(), event.getOrderNo(), event.getOldStatus(), event.getNewStatus());
        } catch (Exception e) {
            log.error("发布订单状态变更事件失败: {}", event, e);
        }
    }
    
    /**
     * 发布会员数据推送事件（给CRM做RFM分析）
     */
    public void publishMemberDataEvent(MemberDataEvent event) {
        try {
            // 设置事件ID和时间
            if (event.getEventId() == null) {
                event.setEventId(UUID.randomUUID().toString());
            }
            if (event.getEventTime() == null) {
                event.setEventTime(LocalDateTime.now());
            }
            
            // 发送到会员推送队列
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.MEMBER_EXCHANGE,
                    RabbitMQConfig.MEMBER_PUSH_ROUTING_KEY,
                    event
            );
            
            log.info("发布会员数据推送事件成功: eventId={}, customerId={}, eventType={}", 
                    event.getEventId(), event.getCustomerId(), event.getEventType());
        } catch (Exception e) {
            log.error("发布会员数据推送事件失败: {}", event, e);
        }
    }
}
