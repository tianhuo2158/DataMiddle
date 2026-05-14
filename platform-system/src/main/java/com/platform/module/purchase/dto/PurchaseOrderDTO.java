package com.platform.module.purchase.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购订单DTO
 * 
 * @author Platform
 * @date 2026-01-26
 */
@Data
public class PurchaseOrderDTO {
    
    /**
     * 采购订单ID
     */
    private Long id;
    
    /**
     * 采购订单号
     */
    private String orderNo;
    
    /**
     * 采购申请单ID
     */
    private Long requestId;
    
    /**
     * 供应商ID
     */
    private Long supplierId;
    
    /**
     * 供应商名称
     */
    private String supplierName;
    
    /**
     * 订单日期
     */
    private LocalDateTime orderDate;
    
    /**
     * 预计交货日期
     */
    private LocalDateTime expectedDeliveryDate;
    
    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 订单状态
     */
    private Integer status;
    
    /**
     * 采购员
     */
    private String purchaser;
    
    /**
     * 付款方式
     */
    private Integer paymentMethod;
    
    /**
     * 交货地址
     */
    private String deliveryAddress;
    
    /**
     * 收货仓库ID
     */
    private Long warehouseId;
    
    /**
     * 收货仓库名称
     */
    private String warehouseName;
    
    /**
     * 联系人
     */
    private String contactPerson;
    
    /**
     * 联系电话
     */
    private String contactPhone;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 订单明细列表
     */
    private List<PurchaseOrderItemDTO> items;
}
