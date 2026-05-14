package com.platform.module.sales.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.sales.entity.SalesDeliveryItem;
import com.platform.module.sales.mapper.SalesDeliveryItemMapper;
import com.platform.module.sales.service.SalesDeliveryItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 销售发货明细Service实现类
 *
 * @author platform
 * @since 2026-02-10
 */
@Service
public class SalesDeliveryItemServiceImpl extends ServiceImpl<SalesDeliveryItemMapper, SalesDeliveryItem> implements SalesDeliveryItemService {

    /**
     * 根据发货单ID查询明细列表
     */
    @Override
    public List<SalesDeliveryItem> listByDeliveryId(Long deliveryId) {
        return this.list(
                new LambdaQueryWrapper<SalesDeliveryItem>()
                        .eq(SalesDeliveryItem::getDeliveryId, deliveryId)
                        .orderByAsc(SalesDeliveryItem::getId)
        );
    }

    /**
     * 批量保存发货明细
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchSave(List<SalesDeliveryItem> items) {
        if (items == null || items.isEmpty()) {
            return true;
        }
        return this.saveBatch(items);
    }
}
