package com.platform.module.purchase.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.purchase.dto.ApproveRequestDTO;
import com.platform.module.purchase.dto.PurchaseRequestDTO;
import com.platform.module.purchase.entity.PurchaseRequest;

/**
 * 采购申请单Service接口
 */
public interface PurchaseRequestService {
    
    /**
     * 创建采购申请单
     */
    PurchaseRequest createRequest(PurchaseRequestDTO dto);
    
    /**
     * 更新采购申请单
     */
    PurchaseRequest updateRequest(PurchaseRequestDTO dto);
    
    /**
     * 删除采购申请单
     */
    void deleteRequest(Long requestId);
    
    /**
     * 查询采购申请单详情
     */
    PurchaseRequestDTO getRequestDetail(Long requestId);
    
    /**
     * 分页查询采购申请单列表
     */
    Page<PurchaseRequest> listRequests(Integer requestStatus, Integer pageNum, Integer pageSize);
    
    /**
     * 审批采购申请单
     */
    void approveRequest(ApproveRequestDTO dto);
    
    /**
     * 取消采购申请单
     */
    void cancelRequest(Long requestId);
    
    /**
     * 生成申请单号
     */
    String generateRequestNo();
}
