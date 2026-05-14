package com.platform.module.crm.event;

import com.platform.module.crm.service.CustomerProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * CRM订单事件监听器
 * 监听订单完成事件，异步更新客户画像（RFM）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CrmOrderEventListener {

    private final CustomerProfileService customerProfileService;

    /**
     * 订单完成时异步更新客户画像
     * 使用 @Async 确保不阻塞主业务流程
     */
    @Async
    @EventListener
    public void onOrderCompleted(OrderCompletedEvent event) {
        try {
            log.info("[CRM] Order completed event received: customerId={}, orderNo={}, amount={}",
                    event.getCustomerId(), event.getOrderNo(), event.getOrderAmount());

            if (event.getCustomerId() == null || event.getOrderNo() == null) {
                log.warn("[CRM] Skipping profile update - missing customerId or orderNo");
                return;
            }

            customerProfileService.updateProfileByOrder(
                    event.getCustomerId(),
                    event.getOrderNo(),
                    event.getOrderAmount(),
                    event.getCategoryCode()
            );

            log.info("[CRM] Profile updated successfully for customerId={}", event.getCustomerId());
        } catch (Exception e) {
            log.error("[CRM] Failed to update profile for customerId={}, orderNo={}",
                    event.getCustomerId(), event.getOrderNo(), e);
        }
    }
}
