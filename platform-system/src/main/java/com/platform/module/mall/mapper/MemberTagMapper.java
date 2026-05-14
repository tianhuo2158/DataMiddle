package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.mall.entity.MemberTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MemberTagMapper extends BaseMapper<MemberTag> {

    @Select("SELECT * FROM member_tag WHERE is_enabled = 1 AND is_deleted = 0 ORDER BY sort_order ASC")
    List<MemberTag> selectEnabled();

    @Select("SELECT * FROM member_tag WHERE tag_level = #{level} AND is_deleted = 0 ORDER BY sort_order ASC")
    List<MemberTag> selectByLevel(String level);
}
