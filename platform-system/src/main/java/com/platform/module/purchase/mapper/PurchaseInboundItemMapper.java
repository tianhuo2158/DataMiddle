package com.platform.module.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.purchase.entity.PurchaseInboundItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购入库明细Mapper
 */
@Mapper
public interface PurchaseInboundItemMapper extends BaseMapper<PurchaseInboundItem> {
}
