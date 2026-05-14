package com.platform.module.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.finance.entity.PaymentApplication;
import org.apache.ibatis.annotations.Mapper;

/**
 * 付款申请Mapper接口
 *
 * @author platform
 * @since 2026-03-23
 */
@Mapper
public interface PaymentApplicationMapper extends BaseMapper<PaymentApplication> {
}
