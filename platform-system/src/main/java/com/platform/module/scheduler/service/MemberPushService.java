package com.platform.module.scheduler.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.event.dto.MemberDataEvent;
import com.platform.module.event.publisher.EventPublisher;
import com.platform.module.masterdata.entity.Customer;
import com.platform.module.masterdata.mapper.CustomerMapper;
import com.platform.module.sales.entity.SalesOrder;
import com.platform.module.sales.mapper.SalesOrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 会员数据推送服务
 * 
 * @author platform
 * @since 2026-01-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MemberPushService {
    
    private final CustomerMapper customerMapper;
    private final SalesOrderMapper salesOrderMapper;
    
    @Autowired(required = false)
    private EventPublisher eventPublisher;
    
    @Autowired(required = false)
    private RedisCacheService redisCacheService;
    
    /**
     * 推送会员基础信息
     */
    public void pushMemberInfo(Long customerId) {
        try {
            Customer customer = customerMapper.selectById(customerId);
            if (customer == null) {
                log.error("客户不存在: customerId={}", customerId);
                return;
            }
            
            // 构建推送数据
            Map<String, Object> data = new HashMap<>();
            data.put("customerId", customer.getId());
            data.put("customerCode", customer.getCustomerCode());
            data.put("customerName", customer.getCustomerName());
            data.put("contactPerson", customer.getContactPerson());
            data.put("contactPhone", customer.getContactPhone());
            data.put("contactAddress", customer.getContactAddress());
            data.put("status", customer.getStatus());
            data.put("createTime", customer.getCreateTime());
            
            // 发布会员数据推送事件
            if (eventPublisher != null) {
                MemberDataEvent event = MemberDataEvent.builder()
                        .customerId(customer.getId())
                        .customerCode(customer.getCustomerCode())
                        .customerName(customer.getCustomerName())
                        .eventType("INFO")
                        .eventTime(LocalDateTime.now())
                        .build();
                
                eventPublisher.publishMemberDataEvent(event);
            }
            
            log.info("推送会员信息成功: customerId={}", customerId);
        } catch (Exception e) {
            log.error("推送会员信息失败: customerId={}", customerId, e);
        }
    }
    
    /**
     * 推送会员订单数据（用于RFM分析）
     */
    public void pushMemberOrderData(Long customerId) {
        try {
            Customer customer = customerMapper.selectById(customerId);
            if (customer == null) {
                log.error("客户不存在: customerId={}", customerId);
                return;
            }
            
            // 先尝试从Redis获取缓存
            Object cachedRfm = null;
            if (redisCacheService != null) {
                cachedRfm = redisCacheService.getMemberRfmCache(customerId);
                if (cachedRfm != null) {
                    log.info("使用会员RFM缓存: customerId={}", customerId);
                }
            }
            
            // 查询会员订单数据
            List<SalesOrder> orders = salesOrderMapper.selectList(
                    new LambdaQueryWrapper<SalesOrder>()
                            .eq(SalesOrder::getCustomerId, customerId)
                            .orderByDesc(SalesOrder::getOrderDate)
            );
            
            // 计算RFM指标
            Map<String, Object> rfmData = calculateRfm(orders);
            
            // 构建推送数据
            Map<String, Object> data = new HashMap<>();
            data.put("customerId", customer.getId());
            data.put("customerCode", customer.getCustomerCode());
            data.put("customerName", customer.getCustomerName());
            data.put("orderCount", orders.size());
            data.put("rfm", rfmData);
            data.put("orders", orders);
            
            // 缓存RFM数据到Redis
            if (redisCacheService != null) {
                redisCacheService.cacheMemberRfm(customerId, rfmData);
                log.debug("缓存会员RFM数据: customerId={}", customerId);
            }
            
            // 发布会员数据推送事件
            if (eventPublisher != null) {
                MemberDataEvent event = MemberDataEvent.builder()
                        .customerId(customer.getId())
                        .customerCode(customer.getCustomerCode())
                        .customerName(customer.getCustomerName())
                        .eventType("ORDER")
                        .eventTime(LocalDateTime.now())
                        .build();
                
                eventPublisher.publishMemberDataEvent(event);
            }
            
            log.info("推送会员订单数据成功: customerId={}, orderCount={}", customerId, orders.size());
        } catch (Exception e) {
            log.error("推送会员订单数据失败: customerId={}", customerId, e);
        }
    }
    
    /**
     * 计算RFM指标
     * R (Recency): 最近一次购买距今天数
     * F (Frequency): 购买频次
     * M (Monetary): 购买金额
     */
    private Map<String, Object> calculateRfm(List<SalesOrder> orders) {
        Map<String, Object> rfm = new HashMap<>();
        
        if (orders.isEmpty()) {
            rfm.put("recency", 0);
            rfm.put("frequency", 0);
            rfm.put("monetary", BigDecimal.ZERO);
            rfm.put("rfmScore", "000");
            return rfm;
        }
        
        // R: 最近一次购买距今天数
        LocalDate lastOrderDate = orders.get(0).getOrderDate();
        long recency = ChronoUnit.DAYS.between(lastOrderDate, LocalDate.now());
        
        // F: 购买频次
        int frequency = orders.size();
        
        // M: 购买总金额
        BigDecimal monetary = orders.stream()
                .map(order -> order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // 计算RFM评分（简化版本）
        int rScore = recency <= 30 ? 5 : recency <= 90 ? 4 : recency <= 180 ? 3 : recency <= 365 ? 2 : 1;
        int fScore = frequency >= 10 ? 5 : frequency >= 5 ? 4 : frequency >= 3 ? 3 : frequency >= 2 ? 2 : 1;
        int mScore = monetary.compareTo(new BigDecimal("10000")) >= 0 ? 5 :
                     monetary.compareTo(new BigDecimal("5000")) >= 0 ? 4 :
                     monetary.compareTo(new BigDecimal("2000")) >= 0 ? 3 :
                     monetary.compareTo(new BigDecimal("500")) >= 0 ? 2 : 1;
        
        rfm.put("recency", recency);
        rfm.put("frequency", frequency);
        rfm.put("monetary", monetary);
        rfm.put("rScore", rScore);
        rfm.put("fScore", fScore);
        rfm.put("mScore", mScore);
        rfm.put("rfmScore", String.format("%d%d%d", rScore, fScore, mScore));
        
        // 客户分类
        String customerType = getCustomerType(rScore, fScore, mScore);
        rfm.put("customerType", customerType);
        
        return rfm;
    }
    
    /**
     * 根据RFM评分确定客户类型
     */
    private String getCustomerType(int r, int f, int m) {
        int totalScore = r + f + m;
        
        if (r >= 4 && f >= 4 && m >= 4) {
            return "重要价值客户";  // 最近购买、购买频繁、购买金额高
        } else if (r >= 4 && f >= 3) {
            return "重要发展客户";  // 最近购买、购买较频繁
        } else if (r >= 4 && f <= 2) {
            return "重要挽留客户";  // 最近购买但频次低
        } else if (r <= 2 && f >= 4 && m >= 4) {
            return "重要唤回客户";  // 很久没买但之前是优质客户
        } else if (totalScore >= 9) {
            return "一般价值客户";
        } else if (r <= 2 && f <= 2) {
            return "潜在流失客户";
        } else {
            return "一般发展客户";
        }
    }
    
    /**
     * 推送会员积分变动
     */
    public void pushMemberPoints(Long customerId, Integer points, String reason) {
        try {
            Customer customer = customerMapper.selectById(customerId);
            if (customer == null) {
                log.error("客户不存在: customerId={}", customerId);
                return;
            }
            
            // 构建推送数据
            Map<String, Object> data = new HashMap<>();
            data.put("customerId", customer.getId());
            data.put("customerCode", customer.getCustomerCode());
            data.put("customerName", customer.getCustomerName());
            data.put("pointsChange", points);
            data.put("reason", reason);
            data.put("changeTime", LocalDateTime.now());
            
            // 发布会员数据推送事件
            if (eventPublisher != null) {
                MemberDataEvent event = MemberDataEvent.builder()
                        .customerId(customer.getId())
                        .customerCode(customer.getCustomerCode())
                        .customerName(customer.getCustomerName())
                        .eventType("POINTS")
                        .eventTime(LocalDateTime.now())
                        .build();
                
                eventPublisher.publishMemberDataEvent(event);
            }
            
            log.info("推送会员积分变动成功: customerId={}, points={}", customerId, points);
        } catch (Exception e) {
            log.error("推送会员积分变动失败: customerId={}", customerId, e);
        }
    }
    
    /**
     * 推送会员等级变更
     */
    public void pushMemberLevel(Long customerId, String oldLevel, String newLevel) {
        try {
            Customer customer = customerMapper.selectById(customerId);
            if (customer == null) {
                log.error("客户不存在: customerId={}", customerId);
                return;
            }
            
            // 构建推送数据
            Map<String, Object> data = new HashMap<>();
            data.put("customerId", customer.getId());
            data.put("customerCode", customer.getCustomerCode());
            data.put("customerName", customer.getCustomerName());
            data.put("oldLevel", oldLevel);
            data.put("newLevel", newLevel);
            data.put("changeTime", LocalDateTime.now());
            
            // 发布会员数据推送事件
            if (eventPublisher != null) {
                MemberDataEvent event = MemberDataEvent.builder()
                        .customerId(customer.getId())
                        .customerCode(customer.getCustomerCode())
                        .customerName(customer.getCustomerName())
                        .eventType("LEVEL")
                        .eventTime(LocalDateTime.now())
                        .build();
                
                eventPublisher.publishMemberDataEvent(event);
            }
            
            log.info("推送会员等级变更成功: customerId={}, level={}->{}", customerId, oldLevel, newLevel);
        } catch (Exception e) {
            log.error("推送会员等级变更失败: customerId={}", customerId, e);
        }
    }
    
    /**
     * 批量推送会员RFM数据
     */
    public void pushRfmDataBatch() {
        try {
            // 查询所有客户
            List<Customer> customers = customerMapper.selectList(
                    new LambdaQueryWrapper<Customer>()
                            .eq(Customer::getStatus, 1)  // 1-启用
            );
            
            log.info("开始批量推送会员RFM数据: 客户数={}", customers.size());
            
            // 批量推送
            for (Customer customer : customers) {
                pushMemberOrderData(customer.getId());
            }
            
            log.info("批量推送会员RFM数据完成: 客户数={}", customers.size());
        } catch (Exception e) {
            log.error("批量推送会员RFM数据失败", e);
        }
    }
}
