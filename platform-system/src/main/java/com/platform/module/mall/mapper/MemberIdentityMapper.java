package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.mall.entity.MemberIdentity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface MemberIdentityMapper extends BaseMapper<MemberIdentity> {

    @Select("SELECT * FROM member_identity WHERE member_id = #{memberId} AND is_deleted = 0")
    List<MemberIdentity> selectByMemberId(@Param("memberId") Long memberId);

    @Select("SELECT * FROM member_identity WHERE identity_type = #{type} AND identity_value = #{value} AND is_deleted = 0 LIMIT 1")
    MemberIdentity selectByTypeAndValue(@Param("type") String type, @Param("value") String value);

    @Select("SELECT * FROM member_identity WHERE member_id = #{memberId} AND identity_type = #{type} AND is_deleted = 0 LIMIT 1")
    MemberIdentity selectByMemberAndType(@Param("memberId") Long memberId, @Param("type") String type);

    @Select("SELECT source_channel AS channel, COUNT(*) AS count FROM member_identity WHERE is_deleted = 0 GROUP BY source_channel ORDER BY count DESC")
    List<Map<String, Object>> channelStats();

    @Select("SELECT identity_type AS type, COUNT(*) AS count FROM member_identity WHERE is_deleted = 0 GROUP BY identity_type ORDER BY count DESC")
    List<Map<String, Object>> typeStats();
}
