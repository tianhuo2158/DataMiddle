package com.platform.module.oms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.oms.entity.OmsOrder;

/**
 * OMS订单服务接口
 */
public interface IOmsOrderService extends IService<OmsOrder> {
    
    /**
     * 分页查询OMS订单
     */
    Page<OmsOrder> pageQuery(Page<OmsOrder> page, String platformType, Integer orderStatus);
    
    /**
     * 根据OMS订单号查询
     */
    OmsOrder getByOmsOrderNo(String omsOrderNo);
    
    /**
     * 根据平台订单号查询
     */
    OmsOrder getByPlatformOrderNo(String platformOrderNo, String platformType);
    
    /**
     * 检查平台订单号是否已存在
     */
    boolean existsByPlatformOrderNo(String platformOrderNo);
    
    /**
     * 创建OMS订单(含明细)
     */
    Long createOrder(OmsOrder order);
    
    /**
     * 更新订单状态
     */
    boolean updateOrderStatus(Long orderId, Integer orderStatus);
}
