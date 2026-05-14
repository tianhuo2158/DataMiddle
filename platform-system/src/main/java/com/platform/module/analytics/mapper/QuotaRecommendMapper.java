package com.platform.module.analytics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.analytics.entity.AnalyticsQuotaRecommend;
import org.apache.ibatis.annotations.Mapper;

/**
 * D4 配额智能推荐 Mapper
 */
@Mapper
public interface QuotaRecommendMapper extends BaseMapper<AnalyticsQuotaRecommend> {
}
