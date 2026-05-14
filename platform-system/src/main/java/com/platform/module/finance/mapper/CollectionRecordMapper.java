package com.platform.module.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.finance.entity.CollectionRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 收款记录Mapper
 *
 * @author platform
 * @since 2026-03-27
 */
@Mapper
public interface CollectionRecordMapper extends BaseMapper<CollectionRecord> {

    /**
     * 根据应收账款ID查询收款记录
     */
    List<CollectionRecord> selectByArId(@Param("arId") Long arId);
}
