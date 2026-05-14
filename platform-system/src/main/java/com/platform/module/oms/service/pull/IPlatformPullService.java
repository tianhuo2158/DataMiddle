package com.platform.module.oms.service.pull;

import com.platform.module.oms.entity.OmsOrder;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 电商平台订单拉取服务接口
 */
public interface IPlatformPullService {
    
    /**
     * 拉取订单
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单列表
     */
    List<OmsOrder> pullOrders(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取平台类型
     */
    String getPlatformType();
}
