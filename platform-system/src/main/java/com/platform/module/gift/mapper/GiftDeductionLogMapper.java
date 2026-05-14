package com.platform.module.gift.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.gift.entity.GiftDeductionLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface GiftDeductionLogMapper extends BaseMapper<GiftDeductionLog> {

    @Select("SELECT * FROM tb_gift_deduction_log " +
            "WHERE alloc_id = #{allocId} ORDER BY create_time DESC LIMIT #{limit}")
    List<GiftDeductionLog> findByAllocId(@Param("allocId") Long allocId,
                                          @Param("limit") int limit);

    @Select("SELECT deduct_type, SUM(deduct_qty) AS totalQty, COUNT(*) AS cnt " +
            "FROM tb_gift_deduction_log WHERE alloc_id = #{allocId} GROUP BY deduct_type")
    List<Map<String, Object>> summaryByAllocId(@Param("allocId") Long allocId);
}
