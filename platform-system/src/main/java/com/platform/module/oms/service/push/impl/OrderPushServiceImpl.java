package com.platform.module.oms.service.push.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.masterdata.entity.Customer;
import com.platform.module.masterdata.entity.Product;
import com.platform.module.masterdata.mapper.ProductMapper;
import com.platform.module.masterdata.service.CustomerService;
import com.platform.module.oms.dto.OrderPushResult;
import com.platform.module.oms.entity.OmsOrder;
import com.platform.module.oms.entity.OmsOrderItem;
import com.platform.module.oms.mapper.OmsOrderItemMapper;
import com.platform.module.oms.service.IOmsOrderService;
import com.platform.module.oms.service.push.IOrderPushService;
import com.platform.module.sales.dto.SalesOrderDTO;
import com.platform.module.sales.dto.SalesOrderItemDTO;
import com.platform.module.sales.service.SalesOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单推送服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderPushServiceImpl implements IOrderPushService {
    
    private final IOmsOrderService omsOrderService;
    private final OmsOrderItemMapper orderItemMapper;
    private final SalesOrderService salesOrderService;
    private final CustomerService customerService;
    private final ProductMapper productMapper;
    
    /**
     * 推送OMS订单到数据中心
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderPushResult pushOrderToPlatform(Long omsOrderId) {
        log.info("开始推送OMS订单到数据中心, omsOrderId: {}", omsOrderId);
        
        OrderPushResult result = new OrderPushResult();
        result.setSuccess(false);
        
        try {
            // 1. 查询OMS订单
            OmsOrder omsOrder = omsOrderService.getById(omsOrderId);
            if (omsOrder == null) {
                result.setErrorMessage("OMS订单不存在: " + omsOrderId);
                return result;
            }
            
            // 2. 检查订单状态
            if (omsOrder.getOrderStatus() < 2) {
                result.setErrorMessage("订单未路由，无法推送");
                return result;
            }
            
            if (Boolean.TRUE.equals(omsOrder.getPushedToPlatform())) {
                result.setErrorMessage("订单已推送，请勿重复推送");
                return result;
            }
            
            // 3. 查询订单明细
            LambdaQueryWrapper<OmsOrderItem> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OmsOrderItem::getOmsOrderId, omsOrderId);
            List<OmsOrderItem> items = orderItemMapper.selectList(wrapper);
            
            if (items.isEmpty()) {
                result.setErrorMessage("订单明细为空");
                return result;
            }
            
            // 4. 构建销售订单请求
            SalesOrderDTO orderRequest = new SalesOrderDTO();
            orderRequest.setWarehouseId(omsOrder.getRoutedWarehouseId());
            orderRequest.setLegalEntityId(omsOrder.getRoutedLegalEntityId());
            orderRequest.setOrderDate(omsOrder.getPlatformCreateTime() != null ? 
                    omsOrder.getPlatformCreateTime().toLocalDate() : java.time.LocalDate.now());
            
            // 查找或创建客户
            Long customerId = findOrCreateCustomer(omsOrder);
            orderRequest.setCustomerId(customerId);
            
            orderRequest.setRemark(String.format(
                    "OMS订单: %s | 平台: %s | 平台订单号: %s | 买家: %s | 收货人: %s | 电话: %s | 地址: %s%s%s%s",
                    omsOrder.getOmsOrderNo(),
                    omsOrder.getPlatformType(),
                    omsOrder.getPlatformOrderNo(),
                    omsOrder.getBuyerNick(),
                    omsOrder.getReceiverName(),
                    omsOrder.getReceiverPhone(),
                    omsOrder.getReceiverProvince(),
                    omsOrder.getReceiverCity(),
                    omsOrder.getReceiverDistrict(),
                    omsOrder.getReceiverAddress()
            ));
            
            // 5. 转换订单明细
            List<SalesOrderItemDTO> detailList = new ArrayList<>();
            for (OmsOrderItem item : items) {
                if (item.getProductCode() == null) {
                    log.warn("商品编码为空，跳过该明细: {}", item.getProductName());
                    continue;
                }
                
                // 根据product_code查询商品
                LambdaQueryWrapper<Product> productWrapper = new LambdaQueryWrapper<>();
                productWrapper.eq(Product::getProductCode, item.getProductCode());
                Product product = productMapper.selectOne(productWrapper);
                
                if (product == null) {
                    log.error("商品不存在: productCode={}, 请确保tb_product表中有该商品", item.getProductCode());
                    throw new RuntimeException("商品不存在: " + item.getProductCode() + 
                            ", 请先在tb_product表中创建该商品");
                }
                
                // 创建订单明细
                SalesOrderItemDTO detailRequest = new SalesOrderItemDTO();
                detailRequest.setProductId(product.getId());  // 使用真实的商品ID
                detailRequest.setQuantity(item.getQuantity());
                detailRequest.setUnitPrice(item.getPrice());
                detailList.add(detailRequest);
                
                log.info("转换订单明细: productCode={}, productId={}, productName={}, quantity={}", 
                        item.getProductCode(), product.getId(), product.getProductName(), item.getQuantity());
            }
            
            if (detailList.isEmpty()) {
                result.setErrorMessage("订单明细转换失败，无法创建订单");
                return result;
            }
            
            orderRequest.setItems(detailList);
            
            // 6. 调用数据中心创建销售订单
            Long salesOrderId = salesOrderService.create(orderRequest);
            
            // 7. 更新OMS订单推送状态
            OmsOrder updateOrder = new OmsOrder();
            updateOrder.setId(omsOrderId);
            updateOrder.setPushedToPlatform(true);
            updateOrder.setPlatformOrderId(salesOrderId);
            updateOrder.setPushTime(LocalDateTime.now());
            updateOrder.setOrderStatus(3); // 更新为"已推送"状态
            updateOrder.setUpdateTime(LocalDateTime.now());
            omsOrderService.updateById(updateOrder);
            
            // 8. 返回成功结果
            result.setSuccess(true);
            result.setPlatformOrderId(salesOrderId);
            result.setMessage("订单推送成功");
            
            log.info("OMS订单推送成功, omsOrderId: {}, salesOrderId: {}", omsOrderId, salesOrderId);
            
        } catch (Exception e) {
            log.error("推送OMS订单失败, omsOrderId: {}", omsOrderId, e);
            result.setErrorMessage("推送失败: " + e.getMessage());
            
            // 记录推送失败原因
            OmsOrder updateOrder = new OmsOrder();
            updateOrder.setId(omsOrderId);
            updateOrder.setPushError(e.getMessage());
            updateOrder.setOrderStatus(5); // 标记为"异常"状态
            updateOrder.setUpdateTime(LocalDateTime.now());
            omsOrderService.updateById(updateOrder);
        }
        
        return result;
    }
    
    /**
     * 批量推送订单
     */
    @Override
    public int batchPushOrders(List<Long> omsOrderIds) {
        int successCount = 0;
        
        for (Long orderId : omsOrderIds) {
            try {
                OrderPushResult result = pushOrderToPlatform(orderId);
                if (result.getSuccess()) {
                    successCount++;
                }
            } catch (Exception e) {
                log.error("批量推送订单失败, orderId: {}", orderId, e);
            }
        }
        
        log.info("批量推送完成, 总数: {}, 成功: {}", omsOrderIds.size(), successCount);
        return successCount;
    }
    
    /**
     * 重试推送失败的订单
     */
    @Override
    public OrderPushResult retryPushOrder(Long omsOrderId) {
        log.info("重试推送订单, omsOrderId: {}", omsOrderId);
        
        // 重置订单状态
        OmsOrder order = new OmsOrder();
        order.setId(omsOrderId);
        order.setPushedToPlatform(false);
        order.setPushError(null);
        order.setOrderStatus(2); // 重置为"已路由"状态
        omsOrderService.updateById(order);
        
        // 重新推送
        return pushOrderToPlatform(omsOrderId);
    }
    
    /**
     * 查找或创建客户
     */
    private Long findOrCreateCustomer(OmsOrder omsOrder) {
        // 尝试根据电话号码查找客户
        if (omsOrder.getReceiverPhone() != null) {
            LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Customer::getContactPhone, omsOrder.getReceiverPhone())
                    .last("LIMIT 1");
            Customer customer = customerService.getOne(wrapper);
            
            if (customer != null) {
                return customer.getId();
            }
        }
        
        // 创建新客户
        Customer newCustomer = new Customer();
        newCustomer.setCustomerCode("C" + System.currentTimeMillis());
        newCustomer.setCustomerName(omsOrder.getReceiverName() != null ? 
                omsOrder.getReceiverName() : omsOrder.getBuyerNick());
        newCustomer.setContactPerson(omsOrder.getReceiverName());
        newCustomer.setContactPhone(omsOrder.getReceiverPhone());
        newCustomer.setContactAddress(
                omsOrder.getReceiverProvince() + omsOrder.getReceiverCity() + 
                omsOrder.getReceiverDistrict() + omsOrder.getReceiverAddress()
        );
        newCustomer.setCustomerType(1); // 个人客户
        newCustomer.setStatus(1);
        newCustomer.setRemark("OMS自动创建 - " + omsOrder.getPlatformType());
        
        customerService.save(newCustomer);
        
        log.info("自动创建客户, customerId: {}, customerCode: {}", 
                newCustomer.getId(), newCustomer.getCustomerCode());
        
        return newCustomer.getId();
    }
}
