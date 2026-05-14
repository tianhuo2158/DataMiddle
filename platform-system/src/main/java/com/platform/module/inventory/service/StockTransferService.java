package com.platform.module.inventory.service;

import com.platform.module.inventory.dto.TransferRequest;
import com.platform.module.inventory.entity.StockTransfer;
import java.util.List;

/**
 * 库存调拨服务
 */
public interface StockTransferService {
    
    /**
     * 创建调拨单
     */
    String createTransfer(TransferRequest request);
    
    /**
     * 审核调拨单
     */
    void auditTransfer(String transferNo, String auditPerson, boolean pass, String reason);
    
    /**
     * 执行调出
     */
    void executeOut(String transferNo, String outPerson);
    
    /**
     * 执行调入
     */
    void executeIn(String transferNo, String inPerson);
    
    /**
     * 取消调拨单
     */
    void cancelTransfer(String transferNo, String reason);
    
    /**
     * 查询调拨单
     */
    StockTransfer getByTransferNo(String transferNo);
    
    /**
     * 查询调拨单列表
     */
    List<StockTransfer> getTransferList(Long warehouseId, Integer status);
}
