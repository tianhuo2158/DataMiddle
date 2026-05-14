package com.platform.module.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.finance.entity.PaymentRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 付款记录Mapper接口
 *
 * @author platform
 * @since 2026-03-23
 */
@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {

    /**
     * 查询应付账款的付款记录列表
     */
    List<PaymentRecord> selectByApId(@Param("apId") Long apId);

    /**
     * 查询付款申请的付款记录列表
     */
    List<PaymentRecord> selectByApplicationId(@Param("applicationId") Long applicationId);
}
