package com.platform.module.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.sales.entity.DeliveryReceipt;
import org.apache.ibatis.annotations.Mapper;

/**
 * 签收记录 Mapper
 *
 * @author system
 * @since 2026-01-26
 */
@Mapper
public interface DeliveryReceiptMapper extends BaseMapper<DeliveryReceipt> {
}
