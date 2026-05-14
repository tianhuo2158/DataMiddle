package com.platform.module.masterdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.masterdata.entity.Customer;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客户Mapper接口
 *
 * @author platform
 * @since 2026-01-02
 */
@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {

}
