package com.platform.module.integration.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.integration.entity.SyncTask;
import org.apache.ibatis.annotations.Mapper;

/**
 * 同步任务Mapper
 */
@Mapper
public interface SyncTaskMapper extends BaseMapper<SyncTask> {
}
