package com.platform.module.event.listener;

import com.platform.module.event.config.RabbitMQConfig;
import com.platform.module.event.dto.OrderStatusEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 订单事件监听器
 * 
 * @author platform
 * @since 2026-01-10
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
public class OrderEventListener {
    
    /**
     * 监听订单状态变更事件 - 用于通知客户、更新统计等
     */
    @RabbitListener(queues = RabbitMQConfig.ORDER_STATUS_QUEUE)
    public void handleOrderStatus(OrderStatusEvent event) {
        try {
            log.info("收到订单状态变更事件: eventId={}, orderNo={}, status={}->{}", 
                    event.getEventId(), 
                    event.getOrderNo(), 
                    event.getOldStatus(), 
                    event.getNewStatus());
            
            // TODO: 这里可以进行以下处理：
            // 1. 发送短信/微信通知给客户
            // 2. 推送到小程序（订单状态更新）
            // 3. 记录订单状态变更日志
            // 4. 更新订单统计数据
            // 5. 如果是"已发货"状态，推送物流信息
            
            // 示例：根据状态执行不同逻辑
            switch (event.getNewStatus()) {
                case "PAID":
                    log.info("订单已支付，触发发货流程: orderNo={}", event.getOrderNo());
                    // TODO: 触发发货流程
                    break;
                case "SHIPPED":
                    log.info("订单已发货，推送物流信息: orderNo={}, logisticsNo={}", 
                            event.getOrderNo(), event.getLogisticsNo());
                    // TODO: 推送物流信息给客户
                    break;
                case "DELIVERED":
                    log.info("订单已签收，触发评价提醒: orderNo={}", event.getOrderNo());
                    // TODO: 发送评价提醒
                    break;
                default:
                    log.info("订单状态更新: orderNo={}, status={}", 
                            event.getOrderNo(), event.getNewStatus());
            }
            
            log.info("订单状态变更事件处理完成: eventId={}", event.getEventId());
        } catch (Exception e) {
            log.error("处理订单状态变更事件失败: {}", event, e);
        }
    }
    
    /**
     * 监听订单回调事件 - 用于回调到OMS等外部系统
     */
    @RabbitListener(queues = RabbitMQConfig.ORDER_CALLBACK_QUEUE)
    public void handleOrderCallback(OrderStatusEvent event) {
        try {
            log.info("收到订单回调事件: eventId={}, orderNo={}, status={}", 
                    event.getEventId(), 
                    event.getOrderNo(), 
                    event.getNewStatus());
            
            // TODO: 这里可以进行以下处理：
            // 1. 回调到OMS系统
            // 2. 回调到电商平台（淘宝/京东等）
            // 3. 推送到旺店通ERP
            
            log.info("订单回调事件处理完成: eventId={}", event.getEventId());
        } catch (Exception e) {
            log.error("处理订单回调事件失败: {}", event, e);
        }
    }
}
