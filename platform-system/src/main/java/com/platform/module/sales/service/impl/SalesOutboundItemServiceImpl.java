package com.platform.module.sales.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.sales.entity.SalesOutboundItem;
import com.platform.module.sales.mapper.SalesOutboundItemMapper;
import com.platform.module.sales.service.SalesOutboundItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 销售出库单明细Service实现类
 * 
 * @author AI Assistant
 * @date 2026-02-10
 */
@Service
public class SalesOutboundItemServiceImpl extends ServiceImpl<SalesOutboundItemMapper, SalesOutboundItem> 
        implements SalesOutboundItemService {
    
    @Override
    public List<SalesOutboundItem> listByOutboundId(Long outboundId) {
        return this.list(
                new LambdaQueryWrapper<SalesOutboundItem>()
                        .eq(SalesOutboundItem::getOutboundId, outboundId)
                        .orderByAsc(SalesOutboundItem::getId)
        );
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchSave(List<SalesOutboundItem> items) {
        return this.saveBatch(items);
    }
}
