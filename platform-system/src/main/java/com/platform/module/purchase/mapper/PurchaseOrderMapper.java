package com.platform.module.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.purchase.entity.PurchaseOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购订单Mapper接口
 */
@Mapper
public interface PurchaseOrderMapper extends BaseMapper<PurchaseOrder> {
}
