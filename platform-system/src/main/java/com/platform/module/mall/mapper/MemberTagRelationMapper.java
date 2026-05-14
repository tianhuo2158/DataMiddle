package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.mall.entity.MemberTagRelation;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MemberTagRelationMapper extends BaseMapper<MemberTagRelation> {

    @Select("SELECT * FROM member_tag_relation WHERE member_id = #{memberId}")
    List<MemberTagRelation> selectByMemberId(@Param("memberId") Long memberId);

    @Select("SELECT DISTINCT member_id FROM member_tag_relation WHERE tag_code = #{tagCode}")
    List<Long> selectMemberIdsByTag(@Param("tagCode") String tagCode);

    @Delete("DELETE FROM member_tag_relation WHERE member_id = #{memberId} AND tag_code = #{tagCode}")
    int deleteByMemberAndTag(@Param("memberId") Long memberId, @Param("tagCode") String tagCode);

    @Select("SELECT COUNT(DISTINCT member_id) FROM member_tag_relation WHERE tag_code = #{tagCode}")
    Long countByTagCode(@Param("tagCode") String tagCode);

    @Select("<script>" +
            "SELECT DISTINCT member_id FROM member_tag_relation " +
            "WHERE tag_code IN " +
            "<foreach collection='tagCodes' item='code' open='(' separator=',' close=')'>" +
            "#{code}" +
            "</foreach>" +
            "</script>")
    List<Long> selectMemberIdsByTags(@Param("tagCodes") List<String> tagCodes);
}
