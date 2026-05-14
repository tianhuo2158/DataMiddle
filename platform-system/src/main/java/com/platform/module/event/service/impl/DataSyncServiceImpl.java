package com.platform.module.event.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.event.dto.InventoryChangeEvent;
import com.platform.module.event.dto.MemberDataEvent;
import com.platform.module.event.dto.OrderStatusEvent;
import com.platform.module.event.publisher.EventPublisher;
import com.platform.module.event.service.DataSyncService;
import com.platform.module.inventory.entity.Stock;
import com.platform.module.inventory.mapper.StockMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据同步服务实现
 * 
 * @author platform
 * @since 2026-01-10
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
public class DataSyncServiceImpl implements DataSyncService {
    
    private final EventPublisher eventPublisher;
    private final StockMapper stockMapper;
    
    @Override
    public void syncInventoryChange(InventoryChangeEvent event) {
        log.info("同步库存变动: productCode={}, changeQty={}", 
                event.getProductCode(), event.getChangeQuantity());
        
        // 发布库存变动事件
        eventPublisher.publishInventoryChangeEvent(event);
    }
    
    @Override
    public void syncOrderStatus(OrderStatusEvent event) {
        log.info("同步订单状态: orderNo={}, status={}->{}", 
                event.getOrderNo(), event.getOldStatus(), event.getNewStatus());
        
        // 发布订单状态变更事件
        eventPublisher.publishOrderStatusEvent(event);
    }
    
    @Override
    public void syncMemberData(MemberDataEvent event) {
        log.info("同步会员数据: customerId={}, eventType={}", 
                event.getCustomerId(), event.getEventType());
        
        // 发布会员数据推送事件
        eventPublisher.publishMemberDataEvent(event);
    }
    
    @Override
    public BigDecimal getRealTimeStock(Long productId, Long warehouseId) {
        // TODO: 优先从Redis缓存读取，缓存miss再查数据库
        Stock stock = stockMapper.selectOne(
                new LambdaQueryWrapper<Stock>()
                        .eq(Stock::getProductId, productId)
                        .eq(Stock::getWarehouseId, warehouseId)
        );
        
        return stock != null ? new BigDecimal(stock.getAvailableQuantity()) : BigDecimal.ZERO;
    }
    
    @Override
    public Map<Long, BigDecimal> getRealTimeStockBatch(List<Long> productIds, Long warehouseId) {
        // TODO: 优先从Redis缓存批量读取
        List<Stock> stocks = stockMapper.selectList(
                new LambdaQueryWrapper<Stock>()
                        .in(Stock::getProductId, productIds)
                        .eq(Stock::getWarehouseId, warehouseId)
        );
        
        return stocks.stream().collect(
                Collectors.toMap(
                        Stock::getProductId,
                        stock -> new BigDecimal(stock.getAvailableQuantity()),
                        BigDecimal::add
                )
        );
    }
}
