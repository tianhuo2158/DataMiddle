package com.platform.module.purchase.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.purchase.entity.PurchaseInbound;

/**
 * 采购入库服务接口
 */
public interface PurchaseInboundService extends IService<PurchaseInbound> {
    
    /**
     * 分页查询入库单
     */
    IPage<PurchaseInbound> pageQuery(int page, int size);
    
    /**
     * 质检合格生成入库单
     */
    PurchaseInbound createFromInspection(Long inspectionId);
    
    /**
     * 手动创建入库单
     */
    PurchaseInbound createManually(PurchaseInbound inbound);
    
    /**
     * 审核入库单
     */
    void approve(Long inboundId, String auditorName, String remark);
    
    /**
     * 执行入库操作
     */
    void executeInbound(Long inboundId);
    
    /**
     * 取消入库单
     */
    void cancel(Long inboundId, String reason);
}
