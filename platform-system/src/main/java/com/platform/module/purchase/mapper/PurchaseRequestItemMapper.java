package com.platform.module.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.purchase.entity.PurchaseRequestItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购申请单明细Mapper接口
 */
@Mapper
public interface PurchaseRequestItemMapper extends BaseMapper<PurchaseRequestItem> {
}
