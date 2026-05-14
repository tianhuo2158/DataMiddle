package com.platform.module.event.integration;

import com.platform.module.event.dto.InventoryChangeEvent;
import com.platform.module.event.dto.MemberDataEvent;
import com.platform.module.event.dto.OrderStatusEvent;
import com.platform.module.event.publisher.EventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 事件集成示例
 * 演示如何在业务代码中触发事件
 * 
 * @author platform
 * @since 2026-01-10
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
public class EventIntegrationExample {
    
    private final EventPublisher eventPublisher;
    
    /**
     * 示例1：库存出库时触发库存变动事件
     * 
     * 在 InventoryServiceImpl.outbound() 方法中调用
     */
    public void triggerInventoryOutboundEvent(
            Long productId, String productCode, String productName,
            Long warehouseId, String warehouseName,
            String batchNo, BigDecimal quantity,
            BigDecimal beforeQty, BigDecimal afterQty,
            String billNo, String operator) {
        
        InventoryChangeEvent event = InventoryChangeEvent.builder()
                .eventType("OUTBOUND")
                .productId(productId)
                .productCode(productCode)
                .productName(productName)
                .warehouseId(warehouseId)
                .warehouseName(warehouseName)
                .batchNo(batchNo)
                .changeQuantity(quantity.negate()) // 负数表示减少
                .beforeQuantity(beforeQty)
                .afterQuantity(afterQty)
                .billNo(billNo)
                .billType("SALES_DELIVERY")
                .operator(operator)
                .build();
        
        eventPublisher.publishInventoryChangeEvent(event);
        log.info("已触发库存出库事件: productCode={}, billNo={}", productCode, billNo);
    }
    
    /**
     * 示例2：库存入库时触发库存变动事件
     * 
     * 在 InventoryServiceImpl.inbound() 方法中调用
     */
    public void triggerInventoryInboundEvent(
            Long productId, String productCode, String productName,
            Long warehouseId, String warehouseName,
            String batchNo, BigDecimal quantity,
            BigDecimal beforeQty, BigDecimal afterQty,
            String billNo, String operator) {
        
        InventoryChangeEvent event = InventoryChangeEvent.builder()
                .eventType("INBOUND")
                .productId(productId)
                .productCode(productCode)
                .productName(productName)
                .warehouseId(warehouseId)
                .warehouseName(warehouseName)
                .batchNo(batchNo)
                .changeQuantity(quantity) // 正数表示增加
                .beforeQuantity(beforeQty)
                .afterQuantity(afterQty)
                .billNo(billNo)
                .billType("PURCHASE_RECEIPT")
                .operator(operator)
                .build();
        
        eventPublisher.publishInventoryChangeEvent(event);
        log.info("已触发库存入库事件: productCode={}, billNo={}", productCode, billNo);
    }
    
    /**
     * 示例3：订单发货时触发订单状态变更事件
     * 
     * 在 SalesOrderServiceImpl.deliver() 方法中调用
     */
    public void triggerOrderShippedEvent(
            String orderNo, Long customerId, String customerName,
            String deliveryNo, String logisticsCompany, String logisticsNo,
            String operator) {
        
        OrderStatusEvent event = OrderStatusEvent.builder()
                .orderNo(orderNo)
                .orderType("SALES")
                .oldStatus("PAID")
                .newStatus("SHIPPED")
                .statusDesc("订单已发货")
                .customerId(customerId)
                .customerName(customerName)
                .logisticsCompany(logisticsCompany)
                .logisticsNo(logisticsNo)
                .deliveryNo(deliveryNo)
                .operator(operator)
                .build();
        
        eventPublisher.publishOrderStatusEvent(event);
        log.info("已触发订单发货事件: orderNo={}, logisticsNo={}", orderNo, logisticsNo);
    }
    
    /**
     * 示例4：订单完成时触发会员数据推送事件（给CRM做RFM分析）
     * 
     * 在 SalesOrderServiceImpl.complete() 方法中调用
     */
    public void triggerMemberOrderCompleteEvent(
            Long customerId, String customerCode, String customerName,
            String mobile, String memberLevel,
            String orderNo, BigDecimal orderAmount, LocalDateTime orderTime,
            List<ProductItem> products, String paymentMethod,
            Boolean usedCoupon, BigDecimal discountAmount, String channel) {
        
        // 构建商品列表
        List<MemberDataEvent.ProductItem> productItems = new ArrayList<>();
        for (ProductItem item : products) {
            productItems.add(MemberDataEvent.ProductItem.builder()
                    .productId(item.getProductId())
                    .productCode(item.getProductCode())
                    .productName(item.getProductName())
                    .category(item.getCategory())
                    .quantity(item.getQuantity())
                    .price(item.getPrice())
                    .amount(item.getAmount())
                    .build());
        }
        
        MemberDataEvent event = MemberDataEvent.builder()
                .eventType("ORDER_COMPLETE")
                .customerId(customerId)
                .customerCode(customerCode)
                .customerName(customerName)
                .mobile(mobile)
                .memberLevel(memberLevel)
                .orderNo(orderNo)
                .orderAmount(orderAmount)
                .orderTime(orderTime)
                .products(productItems)
                .paymentMethod(paymentMethod)
                .usedCoupon(usedCoupon)
                .discountAmount(discountAmount)
                .channel(channel)
                .build();
        
        eventPublisher.publishMemberDataEvent(event);
        log.info("已触发会员订单完成事件: customerId={}, orderAmount={}", customerId, orderAmount);
    }
    
    /**
     * 商品项辅助类
     */
    public static class ProductItem {
        private Long productId;
        private String productCode;
        private String productName;
        private String category;
        private BigDecimal quantity;
        private BigDecimal price;
        private BigDecimal amount;
        
        // Getters
        public Long getProductId() { return productId; }
        public String getProductCode() { return productCode; }
        public String getProductName() { return productName; }
        public String getCategory() { return category; }
        public BigDecimal getQuantity() { return quantity; }
        public BigDecimal getPrice() { return price; }
        public BigDecimal getAmount() { return amount; }
    }
}
