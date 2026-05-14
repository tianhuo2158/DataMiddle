package com.platform.module.scheduler.service;

import com.platform.module.scheduler.dto.RealTimeStockMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * 实时数据推送服务
 * 
 * @author platform
 * @since 2026-01-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RealTimeDataPushService {
    
    private final SimpMessagingTemplate messagingTemplate;
    
    /**
     * 推送实时库存变动到所有订阅客户端
     */
    public void pushStockChange(RealTimeStockMessage message) {
        try {
            // 广播到所有订阅 /topic/stock 的客户端
            messagingTemplate.convertAndSend("/topic/stock", message);
            
            log.info("推送实时库存变动成功: productCode={}, changeQty={}, afterQty={}", 
                    message.getProductCode(), 
                    message.getChangeQuantity(), 
                    message.getAfterQuantity());
        } catch (Exception e) {
            log.error("推送实时库存变动失败: {}", message, e);
        }
    }
    
    /**
     * 推送库存变动到指定仓库的订阅者
     */
    public void pushStockChangeToWarehouse(String warehouseCode, RealTimeStockMessage message) {
        try {
            // 推送到指定仓库频道
            messagingTemplate.convertAndSend("/topic/stock/" + warehouseCode, message);
            
            log.info("推送仓库库存变动成功: warehouse={}, productCode={}, changeQty={}", 
                    warehouseCode,
                    message.getProductCode(), 
                    message.getChangeQuantity());
        } catch (Exception e) {
            log.error("推送仓库库存变动失败: warehouse={}, message={}", warehouseCode, message, e);
        }
    }
    
    /**
     * 推送库存变动到指定用户（例如：店长查看自己店铺的库存）
     */
    public void pushStockChangeToUser(String userId, RealTimeStockMessage message) {
        try {
            // 推送到指定用户的私有队列
            messagingTemplate.convertAndSendToUser(userId, "/queue/stock", message);
            
            log.info("推送用户库存变动成功: userId={}, productCode={}", 
                    userId, 
                    message.getProductCode());
        } catch (Exception e) {
            log.error("推送用户库存变动失败: userId={}, message={}", userId, message, e);
        }
    }
}
