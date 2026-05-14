package com.platform.module.sales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.sales.entity.SalesOutboundOrder;
import java.util.List;
import java.util.Map;

/**
 * 销售出库单Service接口
 * 
 * @author AI Assistant
 * @date 2026-02-10
 */
public interface SalesOutboundService extends IService<SalesOutboundOrder> {
    
    /**
     * 创建出库单（基于订单）
     * 
     * @param orderId 订单ID
     * @return 出库单ID
     */
    Long createOutbound(Long orderId);
    
    /**
     * 审核出库单
     * 
     * @param id 出库单ID
     * @param approved 是否通过（true-通过，false-拒绝）
     * @param auditUser 审核人
     */
    void auditOutbound(Long id, Boolean approved, String auditUser);
    
    /**
     * 确认出库（扣减库存）
     * 
     * @param id 出库单ID
     * @param outboundUser 出库人
     */
    void confirmOutbound(Long id, String outboundUser);
    
    /**
     * 取消出库单
     * 
     * @param id 出库单ID
     */
    void cancelOutbound(Long id);
    
    /**
     * 根据订单ID查询出库单
     * 
     * @param orderId 订单ID
     * @return 出库单列表
     */
    List<SalesOutboundOrder> getByOrderId(Long orderId);
    
    /**
     * 获取出库单详情（含明细）
     * 
     * @param id 出库单ID
     * @return 出库单详情（包含明细列表）
     */
    Map<String, Object> getDetailById(Long id);
    
    /**
     * 出库统计（按状态分组）
     * 
     * @return 统计数据
     */
    Map<String, Long> getStatistics();
}
