package com.platform.module.sales.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.sales.entity.SalesDelivery;
import com.platform.module.sales.entity.SalesDeliveryItem;
import com.platform.module.sales.entity.SalesOutboundOrder;
import com.platform.module.sales.entity.SalesOutboundItem;
import com.platform.module.sales.mapper.SalesDeliveryMapper;
import com.platform.module.sales.service.SalesDeliveryService;
import com.platform.module.sales.service.SalesDeliveryItemService;
import com.platform.module.sales.service.SalesOutboundService;
import com.platform.module.sales.service.SalesOutboundItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 销售发货单Service实现类
 *
 * @author platform
 * @since 2026-02-10
 */
@Service
public class SalesDeliveryServiceImpl extends ServiceImpl<SalesDeliveryMapper, SalesDelivery> implements SalesDeliveryService {

    @Resource
    private SalesDeliveryItemService deliveryItemService;

    @Resource
    private SalesOutboundService outboundOrderService;

    @Resource
    private SalesOutboundItemService outboundItemService;

    /**
     * 根据出库单创建发货单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFromOutbound(Long outboundId) {
        // 1. 查询出库单信息
        SalesOutboundOrder outboundOrder = outboundOrderService.getById(outboundId);
        if (outboundOrder == null) {
            throw new RuntimeException("Outbound order not found: " + outboundId);
        }

        // 2. 查询出库单明细
        List<SalesOutboundItem> outboundItems = outboundItemService.list(
                new LambdaQueryWrapper<SalesOutboundItem>()
                        .eq(SalesOutboundItem::getOutboundId, outboundId)
        );

        if (outboundItems.isEmpty()) {
            throw new RuntimeException("No items found for outbound order: " + outboundId);
        }

        // 3. 创建发货单
        SalesDelivery delivery = new SalesDelivery();
        delivery.setDeliveryNo(generateDeliveryNo());
        delivery.setOutboundId(outboundId);
        delivery.setOrderId(outboundOrder.getOrderId());
        delivery.setOrderNo(outboundOrder.getOrderNo());
        delivery.setWarehouseId(outboundOrder.getWarehouseId());
        delivery.setWarehouseName(outboundOrder.getWarehouseName());
        delivery.setStatus(0); // 待发货
        
        // 计算总数量（出库单明细没有金额字段，只统计数量）
        Integer totalQuantity = outboundItems.stream()
                .map(item -> item.getQuantity() != null ? item.getQuantity() : 0)
                .reduce(0, Integer::sum);
        
        delivery.setTotalAmount(BigDecimal.ZERO); // 金额由订单决定
        delivery.setFreightAmount(BigDecimal.ZERO);
        delivery.setCreateUser("system");

        this.save(delivery);

        // 4. 创建发货明细
        List<SalesDeliveryItem> deliveryItems = new ArrayList<>();
        for (SalesOutboundItem outboundItem : outboundItems) {
            SalesDeliveryItem deliveryItem = new SalesDeliveryItem();
            deliveryItem.setDeliveryId(delivery.getId());
            deliveryItem.setOutboundItemId(outboundItem.getId());
            deliveryItem.setProductId(outboundItem.getProductId());
            deliveryItem.setProductName(outboundItem.getProductName());
            deliveryItem.setProductCode(outboundItem.getProductCode());
            deliveryItem.setQuantity(BigDecimal.valueOf(outboundItem.getQuantity()));
            deliveryItem.setPrice(BigDecimal.ZERO); // 出库单明细没有单价
            deliveryItem.setAmount(BigDecimal.ZERO); // 出库单明细没有金额
            deliveryItem.setBatchNo(outboundItem.getBatchNo());
            deliveryItem.setCreateUser("system");
            deliveryItems.add(deliveryItem);
        }

        deliveryItemService.batchSave(deliveryItems);

        return delivery.getId();
    }

    /**
     * 发货确认（录入物流信息）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmShipment(Long deliveryId, String logisticsCompany, String logisticsNo, String logisticsCode) {
        SalesDelivery delivery = this.getById(deliveryId);
        if (delivery == null) {
            throw new RuntimeException("Delivery not found: " + deliveryId);
        }

        if (delivery.getStatus() != 0) {
            throw new RuntimeException("Only pending delivery can be confirmed");
        }

        delivery.setLogisticsCompany(logisticsCompany);
        delivery.setLogisticsNo(logisticsNo);
        delivery.setLogisticsCode(logisticsCode);
        delivery.setStatus(1); // 已发货
        delivery.setShipTime(LocalDateTime.now());
        delivery.setShipUser("system");
        delivery.setUpdateUser("system");

        return this.updateById(delivery);
    }

    /**
     * 签收确认
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmReceive(Long deliveryId, String confirmUser) {
        SalesDelivery delivery = this.getById(deliveryId);
        if (delivery == null) {
            throw new RuntimeException("Delivery not found: " + deliveryId);
        }

        if (delivery.getStatus() != 1 && delivery.getStatus() != 2) {
            throw new RuntimeException("Only shipped delivery can be confirmed");
        }

        delivery.setStatus(3); // 已签收
        delivery.setConfirmTime(LocalDateTime.now());
        delivery.setConfirmUser(confirmUser);
        delivery.setUpdateUser("system");

        return this.updateById(delivery);
    }

    /**
     * 根据订单ID查询发货单列表
     */
    @Override
    public List<SalesDelivery> listByOrderId(Long orderId) {
        return this.list(
                new LambdaQueryWrapper<SalesDelivery>()
                        .eq(SalesDelivery::getOrderId, orderId)
                        .orderByDesc(SalesDelivery::getCreateTime)
        );
    }

    /**
     * 获取发货单详情（含明细）
     */
    @Override
    public Map<String, Object> getDeliveryDetail(Long deliveryId) {
        SalesDelivery delivery = this.getById(deliveryId);
        if (delivery == null) {
            throw new RuntimeException("Delivery not found: " + deliveryId);
        }

        List<SalesDeliveryItem> items = deliveryItemService.listByDeliveryId(deliveryId);

        Map<String, Object> result = new HashMap<>();
        result.put("delivery", delivery);
        result.put("items", items);

        return result;
    }

    /**
     * 取消发货单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelDelivery(Long deliveryId) {
        SalesDelivery delivery = this.getById(deliveryId);
        if (delivery == null) {
            throw new RuntimeException("Delivery not found: " + deliveryId);
        }

        if (delivery.getStatus() != 0) {
            throw new RuntimeException("Only pending delivery can be cancelled");
        }

        delivery.setStatus(5); // 已取消
        delivery.setUpdateUser("system");

        return this.updateById(delivery);
    }

    /**
     * 生成发货单号
     */
    private String generateDeliveryNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = this.count(
                new LambdaQueryWrapper<SalesDelivery>()
                        .likeRight(SalesDelivery::getDeliveryNo, "DEL" + date)
        );
        return String.format("DEL%s%04d", date, count + 1);
    }
}
