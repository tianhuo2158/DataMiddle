package com.platform.module.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.purchase.entity.PurchaseRequest;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购申请单Mapper接口
 */
@Mapper
public interface PurchaseRequestMapper extends BaseMapper<PurchaseRequest> {
}
