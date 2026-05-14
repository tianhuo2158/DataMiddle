package com.platform.module.quality.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.quality.entity.QualityInspection;
import org.apache.ibatis.annotations.Mapper;

/**
 * 质检单Mapper
 */
@Mapper
public interface QualityInspectionMapper extends BaseMapper<QualityInspection> {
}
