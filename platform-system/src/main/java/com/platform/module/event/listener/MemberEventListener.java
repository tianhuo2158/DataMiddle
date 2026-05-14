package com.platform.module.event.listener;

import com.platform.module.crm.service.CustomerProfileService;
import com.platform.module.event.config.RabbitMQConfig;
import com.platform.module.event.dto.MemberDataEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

/**
 * 会员事件监听器
 * 
 * @author platform
 * @since 2026-01-10
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
public class MemberEventListener {

    private final CustomerProfileService customerProfileService;
    
    /**
     * 监听会员数据推送事件 - 用于推送到CRM做RFM分析
     */
    @RabbitListener(queues = RabbitMQConfig.MEMBER_PUSH_QUEUE)
    public void handleMemberDataPush(MemberDataEvent event) {
        try {
            log.info("收到会员数据推送事件: eventId={}, customerId={}, eventType={}, orderNo={}", 
                    event.getEventId(), 
                    event.getCustomerId(), 
                    event.getEventType(), 
                    event.getOrderNo());
            
            if ("ORDER_COMPLETE".equals(event.getEventType()) && event.getCustomerId() != null) {
                log.info("订单完成，更新CRM客户画像: customerId={}, orderAmount={}", 
                        event.getCustomerId(), event.getOrderAmount());

                // 提取第一个品类作为本次偏好品类
                String categoryCode = null;
                if (!CollectionUtils.isEmpty(event.getProducts())) {
                    categoryCode = event.getProducts().get(0).getCategory();
                }

                customerProfileService.updateProfileByOrder(
                        event.getCustomerId(),
                        event.getOrderNo(),
                        event.getOrderAmount(),
                        categoryCode
                );
            }
            
            log.info("会员数据推送事件处理完成: eventId={}", event.getEventId());
        } catch (Exception e) {
            log.error("处理会员数据推送事件失败: {}", event, e);
        }
    }
}
