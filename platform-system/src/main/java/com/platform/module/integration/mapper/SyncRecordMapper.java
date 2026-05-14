package com.platform.module.integration.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.integration.entity.SyncRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 同步记录Mapper
 */
@Mapper
public interface SyncRecordMapper extends BaseMapper<SyncRecord> {
}
