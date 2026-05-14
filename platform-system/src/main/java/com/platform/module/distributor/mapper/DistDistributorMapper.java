package com.platform.module.distributor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.distributor.entity.DistDistributor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DistDistributorMapper extends BaseMapper<DistDistributor> {

    IPage<DistDistributor> selectPage(
            Page<DistDistributor> page,
            @Param("distributorName") String distributorName,
            @Param("distributorType") Integer distributorType,
            @Param("city") String city,
            @Param("status") Integer status
    );
}
