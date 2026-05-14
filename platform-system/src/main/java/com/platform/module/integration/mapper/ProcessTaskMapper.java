package com.platform.module.integration.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.integration.entity.ProcessTask;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工序任务单 Mapper
 */
@Mapper
public interface ProcessTaskMapper extends BaseMapper<ProcessTask> {
}
