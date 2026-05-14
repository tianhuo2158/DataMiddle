package com.platform.module.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.production.entity.WorkReport;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工序报工Mapper
 *
 * @author platform
 * @since 2026-01-10
 */
@Mapper
public interface WorkReportMapper extends BaseMapper<WorkReport> {
}
