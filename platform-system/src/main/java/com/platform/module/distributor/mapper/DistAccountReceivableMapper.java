package com.platform.module.distributor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.distributor.entity.DistAccountReceivable;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DistAccountReceivableMapper extends BaseMapper<DistAccountReceivable> {

    IPage<DistAccountReceivable> selectPage(
            Page<DistAccountReceivable> page,
            @Param("distributorId") Long distributorId,
            @Param("status") Integer status,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );
}
