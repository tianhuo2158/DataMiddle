package com.platform.module.quality.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.quality.entity.QualityInspection;
import org.apache.ibatis.annotations.Mapper;

/**
 * 质量检验单Mapper（质量管理模块）
 */
@Mapper
public interface QualityInspectionRecordMapper extends BaseMapper<QualityInspection> {
}
