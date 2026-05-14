package com.platform.module.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.purchase.entity.PurchaseInboundItem;
import com.platform.module.purchase.mapper.PurchaseInboundItemMapper;
import com.platform.module.purchase.service.PurchaseInboundItemService;
import org.springframework.stereotype.Service;

/**
 * 采购入库明细服务实现类
 */
@Service
public class PurchaseInboundItemServiceImpl extends ServiceImpl<PurchaseInboundItemMapper, PurchaseInboundItem> 
        implements PurchaseInboundItemService {
}
