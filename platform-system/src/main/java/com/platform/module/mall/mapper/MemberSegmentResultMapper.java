package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.mall.entity.MemberSegmentResult;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MemberSegmentResultMapper extends BaseMapper<MemberSegmentResult> {

    @Select("SELECT member_id FROM member_segment_result WHERE segment_id = #{segmentId}")
    List<Long> selectMemberIdsBySegment(@Param("segmentId") Long segmentId);

    @Select("SELECT COUNT(*) FROM member_segment_result WHERE segment_id = #{segmentId}")
    Long countBySegment(@Param("segmentId") Long segmentId);

    @Delete("DELETE FROM member_segment_result WHERE segment_id = #{segmentId}")
    int deleteBySegment(@Param("segmentId") Long segmentId);
}
