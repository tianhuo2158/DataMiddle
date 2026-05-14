package com.platform.module.sales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.sales.entity.SalesOutboundItem;
import java.util.List;

/**
 * 销售出库单明细Service接口
 * 
 * @author AI Assistant
 * @date 2026-02-10
 */
public interface SalesOutboundItemService extends IService<SalesOutboundItem> {
    
    /**
     * 根据出库单ID查询明细
     * 
     * @param outboundId 出库单ID
     * @return 出库明细列表
     */
    List<SalesOutboundItem> listByOutboundId(Long outboundId);
    
    /**
     * 批量保存出库明细
     * 
     * @param items 明细列表
     * @return 是否成功
     */
    boolean batchSave(List<SalesOutboundItem> items);
}
