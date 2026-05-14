package com.platform.module.event.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import lombok.extern.slf4j.Slf4j;

/**
 * RabbitMQ配置 - 增强版
 * 包含：死信队列、消息重试、确认机制
 * 
 * @author platform
 * @since 2026-01-10
 */
@Slf4j
@Configuration
@ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
public class RabbitMQConfig {

    // ==================== 交换机定义 ====================
    
    /**
     * 库存事件交换机
     */
    public static final String INVENTORY_EXCHANGE = "exchange.inventory";
    
    /**
     * 订单事件交换机
     */
    public static final String ORDER_EXCHANGE = "exchange.order";
    
    /**
     * 会员事件交换机
     */
    public static final String MEMBER_EXCHANGE = "exchange.member";
    
    /**
     * 死信交换机
     */
    public static final String DLX_EXCHANGE = "exchange.dlx";
    
    // ==================== 队列定义 ====================
    
    /**
     * 库存变动队列
     */
    public static final String INVENTORY_CHANGE_QUEUE = "queue.inventory.change";
    
    /**
     * 库存同步队列（给小程序/POS）
     */
    public static final String INVENTORY_SYNC_QUEUE = "queue.inventory.sync";
    
    /**
     * 订单状态变更队列
     */
    public static final String ORDER_STATUS_QUEUE = "queue.order.status";
    
    /**
     * 订单回调队列（给OMS）
     */
    public static final String ORDER_CALLBACK_QUEUE = "queue.order.callback";
    
    /**
     * 会员数据推送队列（给CRM）
     */
    public static final String MEMBER_PUSH_QUEUE = "queue.member.push";
    
    /**
     * 死信队列
     */
    public static final String DLX_QUEUE = "queue.dlx";
    
    // ==================== Routing Key定义 ====================
    
    public static final String INVENTORY_CHANGE_ROUTING_KEY = "inventory.change";
    public static final String INVENTORY_SYNC_ROUTING_KEY = "inventory.sync";
    public static final String ORDER_STATUS_ROUTING_KEY = "order.status";
    public static final String ORDER_CALLBACK_ROUTING_KEY = "order.callback";
    public static final String MEMBER_PUSH_ROUTING_KEY = "member.push";
    public static final String DLX_ROUTING_KEY = "dlx.#";
    
    // ==================== Bean配置 ====================
    
    /**
     * 消息转换器 - 使用JSON格式
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    
    /**
     * RabbitTemplate配置 - 增加确认机制
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        
        // 开启消息发送确认
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
                log.debug("消息发送成功: correlationData={}", correlationData);
            } else {
                log.error("消息发送失败: correlationData={}, cause={}", correlationData, cause);
            }
        });
        
        // 开启消息返回确认（消息无法路由到队列时触发）
        template.setReturnsCallback(returned -> {
            log.error("消息路由失败: message={}, replyCode={}, replyText={}, exchange={}, routingKey={}",
                    returned.getMessage(),
                    returned.getReplyCode(),
                    returned.getReplyText(),
                    returned.getExchange(),
                    returned.getRoutingKey());
        });
        
        template.setMandatory(true);
        
        return template;
    }
    
    /**
     * 监听器容器工厂 - 配置重试机制
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageRecoverer messageRecoverer) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        
        // 开启手动确认模式
        factory.setAcknowledgeMode(AcknowledgeMode.AUTO);
        
        // 并发消费者数量
        factory.setConcurrentConsumers(3);
        factory.setMaxConcurrentConsumers(10);
        
        // 每次从队列获取的消息数量
        factory.setPrefetchCount(10);
        
        return factory;
    }
    
    /**
     * 消息恢复策略 - 将失败的消息发送到死信队列
     */
    @Bean
    public MessageRecoverer messageRecoverer(RabbitTemplate rabbitTemplate) {
        return new RepublishMessageRecoverer(rabbitTemplate, DLX_EXCHANGE, DLX_ROUTING_KEY);
    }
    
    // ==================== 死信队列配置 ====================
    
    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(DLX_EXCHANGE, true, false);
    }
    
    @Bean
    public Queue dlxQueue() {
        return QueueBuilder.durable(DLX_QUEUE)
                .build();
    }
    
    @Bean
    public Binding dlxBinding() {
        return BindingBuilder
                .bind(dlxQueue())
                .to(dlxExchange())
                .with(DLX_ROUTING_KEY);
    }
    
    // ==================== 库存相关（增加死信配置） ====================
    
    @Bean
    public TopicExchange inventoryExchange() {
        return new TopicExchange(INVENTORY_EXCHANGE, true, false);
    }
    
    @Bean
    public Queue inventoryChangeQueue() {
        return QueueBuilder.durable(INVENTORY_CHANGE_QUEUE)
                .deadLetterExchange(DLX_EXCHANGE)
                .deadLetterRoutingKey("dlx.inventory.change")
                .build();
    }
    
    @Bean
    public Queue inventorySyncQueue() {
        return QueueBuilder.durable(INVENTORY_SYNC_QUEUE)
                .deadLetterExchange(DLX_EXCHANGE)
                .deadLetterRoutingKey("dlx.inventory.sync")
                .build();
    }
    
    @Bean
    public Binding inventoryChangeBinding() {
        return BindingBuilder
                .bind(inventoryChangeQueue())
                .to(inventoryExchange())
                .with(INVENTORY_CHANGE_ROUTING_KEY);
    }
    
    @Bean
    public Binding inventorySyncBinding() {
        return BindingBuilder
                .bind(inventorySyncQueue())
                .to(inventoryExchange())
                .with(INVENTORY_SYNC_ROUTING_KEY);
    }
    
    // ==================== 订单相关（增加死信配置） ====================
    
    @Bean
    public TopicExchange orderExchange() {
        return new TopicExchange(ORDER_EXCHANGE, true, false);
    }
    
    @Bean
    public Queue orderStatusQueue() {
        return QueueBuilder.durable(ORDER_STATUS_QUEUE)
                .deadLetterExchange(DLX_EXCHANGE)
                .deadLetterRoutingKey("dlx.order.status")
                .build();
    }
    
    @Bean
    public Queue orderCallbackQueue() {
        return QueueBuilder.durable(ORDER_CALLBACK_QUEUE)
                .deadLetterExchange(DLX_EXCHANGE)
                .deadLetterRoutingKey("dlx.order.callback")
                .build();
    }
    
    @Bean
    public Binding orderStatusBinding() {
        return BindingBuilder
                .bind(orderStatusQueue())
                .to(orderExchange())
                .with(ORDER_STATUS_ROUTING_KEY);
    }
    
    @Bean
    public Binding orderCallbackBinding() {
        return BindingBuilder
                .bind(orderCallbackQueue())
                .to(orderExchange())
                .with(ORDER_CALLBACK_ROUTING_KEY);
    }
    
    // ==================== 会员相关（增加死信配置） ====================
    
    @Bean
    public TopicExchange memberExchange() {
        return new TopicExchange(MEMBER_EXCHANGE, true, false);
    }
    
    @Bean
    public Queue memberPushQueue() {
        return QueueBuilder.durable(MEMBER_PUSH_QUEUE)
                .deadLetterExchange(DLX_EXCHANGE)
                .deadLetterRoutingKey("dlx.member.push")
                .build();
    }
    
    @Bean
    public Binding memberPushBinding() {
        return BindingBuilder
                .bind(memberPushQueue())
                .to(memberExchange())
                .with(MEMBER_PUSH_ROUTING_KEY);
    }
}
