package com.platform.module.distributor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.distributor.entity.DistOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DistOrderMapper extends BaseMapper<DistOrder> {

    IPage<DistOrder> selectPage(
            Page<DistOrder> page,
            @Param("distributorId") Long distributorId,
            @Param("orderStatus") Integer orderStatus,
            @Param("paymentStatus") Integer paymentStatus,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );
}
