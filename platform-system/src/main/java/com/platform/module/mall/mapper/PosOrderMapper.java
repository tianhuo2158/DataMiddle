package com.platform.module.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.mall.entity.PosOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface PosOrderMapper extends BaseMapper<PosOrder> {

    @Select("SELECT * FROM pos_order WHERE member_id = #{memberId} AND is_deleted = 0 ORDER BY consume_time DESC")
    List<PosOrder> selectByMemberId(@Param("memberId") Long memberId);

    @Select("SELECT * FROM pos_order WHERE pos_order_no = #{posOrderNo} AND is_deleted = 0 LIMIT 1")
    PosOrder selectByPosOrderNo(@Param("posOrderNo") String posOrderNo);

    @Select("SELECT * FROM pos_order WHERE store_id = #{storeId} AND consume_time >= #{startTime} AND consume_time <= #{endTime} AND is_deleted = 0")
    List<PosOrder> selectByStoreAndTime(@Param("storeId") Long storeId,
                                         @Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime);
}
