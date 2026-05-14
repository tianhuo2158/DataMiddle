package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.mall.entity.MallPayment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 支付记录Mapper接口
 *
 * @author platform
 * @since 2026-02-07
 */
@Mapper
public interface MallPaymentMapper extends BaseMapper<MallPayment> {
}
