package com.platform.module.purchase.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.purchase.dto.PurchaseOrderApprovalDTO;
import com.platform.module.purchase.dto.PurchaseOrderCreateDTO;
import com.platform.module.purchase.entity.PurchaseOrder;
import com.platform.module.purchase.entity.PurchaseOrderItem;
import com.platform.module.purchase.entity.PurchaseOrderApproval;

import java.util.List;

/**
 * 采购订单Service接口
 */
public interface PurchaseOrderService extends IService<PurchaseOrder> {
    
    /**
     * 创建采购订单
     */
    Long createOrder(PurchaseOrderCreateDTO createDTO);
    
    /**
     * 提交审批
     */
    boolean submitForApproval(Long orderId);
    
    /**
     * 审批通过
     */
    boolean approveOrder(PurchaseOrderApprovalDTO approvalDTO);
    
    /**
     * 审批拒绝
     */
    boolean rejectOrder(PurchaseOrderApprovalDTO approvalDTO);
    
    /**
     * 发送给供应商
     */
    boolean sendToSupplier(Long orderId);
    
    /**
     * 供应商确认
     */
    boolean supplierConfirm(Long orderId, String promisedDate);
    
    /**
     * 取消订单
     */
    boolean cancelOrder(Long orderId, String reason);
    
    /**
     * 删除订单
     */
    boolean deleteOrder(Long orderId);
    
    /**
     * 查询订单详情
     */
    PurchaseOrder getOrderDetail(Long orderId);
    
    /**
     * 分页查询订单列表
     */
    Page<PurchaseOrder> queryOrders(int page, int pageSize, Integer status, String orderNo, Long supplierId);
    
    /**
     * 查询订单明细列表
     */
    List<PurchaseOrderItem> getOrderItems(Long orderId);
    
    /**
     * 查询订单审批记录
     */
    List<PurchaseOrderApproval> getOrderApprovals(Long orderId);
    
    /**
     * 按状态统计订单数量
     */
    List<Object> countOrdersByStatus(Long legalEntityId);
}

