package com.platform.module.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.platform.module.inventory.entity.BatchTrace;
import com.platform.module.inventory.vo.BatchTraceVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 批次追溯Mapper接口
 *
 * @author platform
 * @since 2026-01-07
 */
@Mapper
public interface BatchTraceMapper extends BaseMapper<BatchTrace> {

    /**
     * 查询批次追溯记录
     *
     * @param batchNo 批次号
     * @return 追溯记录列表
     */
    List<BatchTraceVO> selectTraceByBatchNo(@Param("batchNo") String batchNo);

    /**
     * 根据单据号查询追溯记录
     *
     * @param relatedDocNo 单据号
     * @return 追溯记录列表
     */
    List<BatchTraceVO> selectTraceByDocNo(@Param("relatedDocNo") String relatedDocNo);
}
