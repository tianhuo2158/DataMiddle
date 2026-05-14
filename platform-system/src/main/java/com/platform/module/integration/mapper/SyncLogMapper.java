package com.platform.module.integration.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.integration.entity.SyncLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 同步日志Mapper
 */
@Mapper
public interface SyncLogMapper extends BaseMapper<SyncLog> {
}
