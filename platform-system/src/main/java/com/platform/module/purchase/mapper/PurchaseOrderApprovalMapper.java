package com.platform.module.purchase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.purchase.entity.PurchaseOrderApproval;
import org.apache.ibatis.annotations.Mapper;

/**
 * 采购订单审批记录Mapper接口
 */
@Mapper
public interface PurchaseOrderApprovalMapper extends BaseMapper<PurchaseOrderApproval> {
}
