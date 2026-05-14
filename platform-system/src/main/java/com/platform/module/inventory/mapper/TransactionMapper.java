package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.Transaction;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存事务Mapper
 *
 * @author platform
 * @since 2026-01-03
 */
@Mapper
public interface TransactionMapper extends BaseMapper<Transaction> {
}
