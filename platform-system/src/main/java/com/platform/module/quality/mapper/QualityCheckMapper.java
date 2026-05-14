package com.platform.module.quality.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.quality.entity.QualityCheck;
import org.apache.ibatis.annotations.Mapper;

/**
 * 质检单Mapper
 */
@Mapper
public interface QualityCheckMapper extends BaseMapper<QualityCheck> {
}
