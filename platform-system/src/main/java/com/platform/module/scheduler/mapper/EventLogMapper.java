package com.platform.module.scheduler.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.scheduler.entity.EventLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 事件日志Mapper
 * 
 * @author platform
 * @since 2026-01-11
 */
@Mapper
public interface EventLogMapper extends BaseMapper<EventLog> {
}
