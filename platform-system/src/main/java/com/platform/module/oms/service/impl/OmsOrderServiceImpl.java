package com.platform.module.oms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.oms.entity.OmsOrder;
import com.platform.module.oms.entity.OmsOrderItem;
import com.platform.module.oms.mapper.OmsOrderItemMapper;
import com.platform.module.oms.mapper.OmsOrderMapper;
import com.platform.module.oms.service.IOmsOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * OMS订单服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OmsOrderServiceImpl extends ServiceImpl<OmsOrderMapper, OmsOrder> implements IOmsOrderService {
    
    private final OmsOrderItemMapper orderItemMapper;
    
    /**
     * 分页查询OMS订单
     */
    @Override
    public Page<OmsOrder> pageQuery(Page<OmsOrder> page, String platformType, Integer orderStatus) {
        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(platformType)) {
            wrapper.eq(OmsOrder::getPlatformType, platformType);
        }
        
        if (orderStatus != null) {
            wrapper.eq(OmsOrder::getOrderStatus, orderStatus);
        }
        
        wrapper.orderByDesc(OmsOrder::getCreateTime);
        
        return this.page(page, wrapper);
    }
    
    /**
     * 根据OMS订单号查询
     */
    @Override
    public OmsOrder getByOmsOrderNo(String omsOrderNo) {
        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsOrder::getOmsOrderNo, omsOrderNo);
        return this.getOne(wrapper);
    }
    
    /**
     * 根据平台订单号查询
     */
    @Override
    public OmsOrder getByPlatformOrderNo(String platformOrderNo, String platformType) {
        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsOrder::getPlatformOrderNo, platformOrderNo);
        wrapper.eq(OmsOrder::getPlatformType, platformType);
        return this.getOne(wrapper);
    }
    
    /**
     * 检查平台订单号是否已存在
     */
    @Override
    public boolean existsByPlatformOrderNo(String platformOrderNo) {
        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OmsOrder::getPlatformOrderNo, platformOrderNo);
        return this.count(wrapper) > 0;
    }
    
    /**
     * 创建OMS订单(含明细)
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(OmsOrder order) {
        // 生成OMS订单号
        String omsOrderNo = generateOmsOrderNo();
        order.setOmsOrderNo(omsOrderNo);
        order.setOrderStatus(1); // 待处理
        order.setPushedToPlatform(false);
        
        // 保存订单主表
        this.save(order);
        
        // 保存订单明细
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (OmsOrderItem item : order.getItems()) {
                item.setOmsOrderId(order.getId());
                item.setOmsOrderNo(omsOrderNo);
                orderItemMapper.insert(item);
            }
            log.info("创建OMS订单明细成功, omsOrderNo: {}, itemCount: {}", 
                    omsOrderNo, order.getItems().size());
        }
        
        log.info("创建OMS订单成功, omsOrderNo: {}, platformOrderNo: {}", 
                omsOrderNo, order.getPlatformOrderNo());
        
        return order.getId();
    }
    
    /**
     * 更新订单状态
     */
    @Override
    public boolean updateOrderStatus(Long orderId, Integer orderStatus) {
        OmsOrder order = new OmsOrder();
        order.setId(orderId);
        order.setOrderStatus(orderStatus);
        order.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(order);
    }
    
    /**
     * 生成OMS订单号
     * 格式: OMS + yyyyMMddHHmmss + 4位随机数
     */
    private String generateOmsOrderNo() {
        String timestamp = java.time.format.DateTimeFormatter
                .ofPattern("yyyyMMddHHmmss")
                .format(LocalDateTime.now());
        int random = (int) (Math.random() * 9000) + 1000;
        return "OMS" + timestamp + random;
    }
}
