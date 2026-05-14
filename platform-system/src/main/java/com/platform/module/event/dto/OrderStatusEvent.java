package com.platform.module.event.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单状态变更事件
 * 
 * @author platform
 * @since 2026-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 事件ID
     */
    private String eventId;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 订单类型：SALES-销售订单, PURCHASE-采购订单, PRODUCTION-生产工单
     */
    private String orderType;
    
    /**
     * 旧状态
     */
    private String oldStatus;
    
    /**
     * 新状态
     */
    private String newStatus;
    
    /**
     * 状态描述
     */
    private String statusDesc;
    
    /**
     * 客户ID（销售订单）
     */
    private Long customerId;
    
    /**
     * 客户名称
     */
    private String customerName;
    
    /**
     * 物流公司
     */
    private String logisticsCompany;
    
    /**
     * 物流单号
     */
    private String logisticsNo;
    
    /**
     * 出库单号
     */
    private String deliveryNo;
    
    /**
     * 回调类型：WMS-仓库系统, WDT-旺店通, OMS-订单系统
     */
    private String callbackType;
    
    /**
     * 外部订单号
     */
    private String externalOrderNo;
    
    /**
     * 快递单号
     */
    private String trackingNo;
    
    /**
     * 操作人
     */
    private String operator;
    
    /**
     * 事件发生时间
     */
    private LocalDateTime eventTime;
    
    /**
     * 备注
     */
    private String remark;
}
