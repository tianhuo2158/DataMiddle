package com.platform.module.oms.service.routing;

import com.platform.module.oms.dto.MultiWarehouseRoutingResult;
import com.platform.module.oms.dto.OrderRoutingRequest;
import com.platform.module.oms.dto.OrderRoutingResult;

/**
 * 订单路由服务接口
 */
public interface IOrderRoutingService {
    
    /**
     * 路由订单到最优仓库
     * 
     * @param request 路由请求
     * @return 路由结果
     */
    OrderRoutingResult routeOrder(OrderRoutingRequest request);
    
    /**
     * 路由OMS订单
     * 
     * @param omsOrderId OMS订单ID
     * @return 路由结果
     */
    OrderRoutingResult routeOrder(Long omsOrderId);
    
    /**
     * 应用路由结果到订单
     * 
     * @param omsOrderId OMS订单ID
     * @param result 路由结果
     * @return 是否成功
     */
    boolean applyRoutingResult(Long omsOrderId, OrderRoutingResult result);
    
    /**
     * 多仓拆单路由（智能拆单）
     * 当单个仓库库存不足时，自动拆分到多个仓库
     * 
     * @param omsOrderId OMS订单ID
     * @return 多仓拆单路由结果
     */
    MultiWarehouseRoutingResult routeOrderWithSplit(Long omsOrderId);
    
    /**
     * 应用多仓拆单路由结果
     * 
     * @param omsOrderId 原始订单ID
     * @param result 拆单路由结果
     * @return 是否成功
     */
    boolean applyMultiWarehouseRouting(Long omsOrderId, MultiWarehouseRoutingResult result);
}
