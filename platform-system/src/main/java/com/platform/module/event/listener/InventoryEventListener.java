package com.platform.module.event.listener;

import com.platform.module.event.config.RabbitMQConfig;
import com.platform.module.event.dto.InventoryChangeEvent;
import com.platform.module.scheduler.dto.RealTimeStockMessage;
import com.platform.module.scheduler.service.RealTimeDataPushService;
import com.platform.module.scheduler.service.RedisCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 库存事件监听器
 * 
 * @author platform
 * @since 2026-01-10
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
public class InventoryEventListener {
    
    @Autowired(required = false)
    private RealTimeDataPushService realTimeDataPushService;
    
    @Autowired(required = false)
    private RedisCacheService redisCacheService;
    
    @Autowired(required = false)
    private com.platform.module.scheduler.service.EventLogService eventLogService;
    
    /**
     * 监听库存变动事件 - 用于记录日志、数据统计等
     */
    @RabbitListener(queues = RabbitMQConfig.INVENTORY_CHANGE_QUEUE)
    public void handleInventoryChange(InventoryChangeEvent event) {
        try {
            log.info("收到库存变动事件: eventId={}, productCode={}, changeQty={}, billNo={}", 
                    event.getEventId(), 
                    event.getProductCode(), 
                    event.getChangeQuantity(), 
                    event.getBillNo());
            
            // 1. 记录库存变动日志到事件日志表
            if (eventLogService != null) {
                eventLogService.logInventoryEvent(event, "SUCCESS", null);
            }
            
            // 2. 更新库存统计数据（供BI分析使用）
            // 3. 触发库存预警检查（已在SafetyStockService实现）
            
            // 4. 删除Redis缓存中的库存数据（下次查询时重新加载）
            if (redisCacheService != null) {
                String warehouseCode = event.getWarehouseId() != null ? event.getWarehouseId().toString() : null;
                redisCacheService.deleteStockCache(event.getProductCode(), warehouseCode);
                log.debug("清除库存缓存: productCode={}, warehouseCode={}", 
                        event.getProductCode(), warehouseCode);
            }
            
            log.info("库存变动事件处理完成: eventId={}", event.getEventId());
        } catch (Exception e) {
            log.error("处理库存变动事件失败: {}", event, e);
            
            // 记录失败日志
            if (eventLogService != null) {
                eventLogService.logInventoryEvent(event, "FAILED", e.getMessage());
            }
            
            // 抛出异常触发重试
            throw e;
        }
    }
    
    /**
     * 监听库存同步事件 - 用于实时推送到小程序/POS
     */
    @RabbitListener(queues = RabbitMQConfig.INVENTORY_SYNC_QUEUE)
    public void handleInventorySync(InventoryChangeEvent event) {
        try {
            log.info("收到库存同步事件: eventId={}, productCode={}, afterQty={}", 
                    event.getEventId(), 
                    event.getProductCode(), 
                    event.getAfterQuantity());
            
            // 转换为实时消息格式
            RealTimeStockMessage message = RealTimeStockMessage.builder()
                    .productCode(event.getProductCode())
                    .productName(event.getProductName())
                    .warehouseCode(event.getWarehouseId() != null ? event.getWarehouseId().toString() : null)
                    .warehouseName(event.getWarehouseName())
                    .batchNo(event.getBatchNo())
                    .beforeQuantity(event.getBeforeQuantity())
                    .changeQuantity(event.getChangeQuantity())
                    .afterQuantity(event.getAfterQuantity())
                    .availableQuantity(null)  // InventoryChangeEvent中没有此字段
                    .lockedQuantity(null)      // InventoryChangeEvent中没有此字段
                    .changeType(event.getEventType())  // 使用eventType
                    .billNo(event.getBillNo())
                    .businessType(event.getBillType())  // 使用billType
                    .changeTime(event.getEventTime())
                    .operator(event.getOperator())
                    .eventId(event.getEventId())
                    .build();
            
            // 1. 通过WebSocket推送到在线的小程序用户
            if (realTimeDataPushService != null) {
                realTimeDataPushService.pushStockChange(message);
                
                // 同时推送到指定仓库频道
                if (event.getWarehouseId() != null) {
                    realTimeDataPushService.pushStockChangeToWarehouse(event.getWarehouseId().toString(), message);
                }
            }
            
            // 2. 推送到门店POS系统（通过仓库频道实现）
            
            // 3. 更新Redis缓存中的库存数据
            if (redisCacheService != null) {
                String warehouseCode = event.getWarehouseId() != null ? event.getWarehouseId().toString() : null;
                redisCacheService.cacheStock(
                        event.getProductCode(), 
                        warehouseCode, 
                        message
                );
                log.debug("更新库存缓存: productCode={}, warehouseCode={}, afterQty={}", 
                        event.getProductCode(), warehouseCode, event.getAfterQuantity());
            }
            
            // 4. 推送到OMS系统（通过订阅该队列实现）
            
            log.info("库存同步事件处理完成: eventId={}", event.getEventId());
        } catch (Exception e) {
            log.error("处理库存同步事件失败: {}", event, e);
        }
    }
}
