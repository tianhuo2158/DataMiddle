package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.mall.entity.MemberSegment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MemberSegmentMapper extends BaseMapper<MemberSegment> {

    @Select("SELECT * FROM member_segment WHERE status = 1 AND is_deleted = 0")
    List<MemberSegment> selectEnabled();

    @Select("SELECT * FROM member_segment WHERE refresh_mode = #{mode} AND status = 1 AND is_deleted = 0")
    List<MemberSegment> selectByRefreshMode(String mode);
}
