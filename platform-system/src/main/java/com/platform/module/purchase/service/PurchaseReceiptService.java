package com.platform.module.purchase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.purchase.entity.PurchaseReceipt;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * 采购收货单Service接口
 */
public interface PurchaseReceiptService extends IService<PurchaseReceipt> {

    /**
     * 分页查询收货单
     */
    Page<PurchaseReceipt> pageReceipts(Page<PurchaseReceipt> page, PurchaseReceipt query);

    /**
     * 根据ID查询收货单详情（包含明细）
     */
    PurchaseReceipt getReceiptWithItems(Long id);

    /**
     * 创建收货单（基于采购订单）
     */
    PurchaseReceipt createReceipt(Long orderId);

    /**
     * 收货登记
     */
    Boolean receiveGoods(Long receiptId, List<Long> itemIds);

    /**
     * 提交质检
     */
    Boolean submitQualityCheck(Long receiptId);

    /**
     * 生成入库单
     */
    Long generateInbound(Long receiptId);

    /**
     * 取消收货单
     */
    Boolean cancelReceipt(Long receiptId, String reason);

    /**
     * 根据订单ID查询收货单列表
     */
    List<PurchaseReceipt> listByOrderId(Long orderId);

    /**
     * 统计收货进度
     */
    Object getReceiptStatistics(Long orderId);
}
