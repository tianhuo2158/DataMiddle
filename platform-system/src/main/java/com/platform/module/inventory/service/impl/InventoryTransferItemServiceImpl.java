package com.platform.module.inventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.inventory.entity.InventoryTransferItem;
import com.platform.module.inventory.mapper.InventoryTransferItemMapper;
import com.platform.module.inventory.service.InventoryTransferItemService;
import org.springframework.stereotype.Service;

/**
 * 库存调拨明细Service实现类
 */
@Service
public class InventoryTransferItemServiceImpl 
    extends ServiceImpl<InventoryTransferItemMapper, InventoryTransferItem>
    implements InventoryTransferItemService {
}
