package com.platform.module.masterdata.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.masterdata.entity.Channel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 渠道主数据 Mapper
 */
@Mapper
public interface ChannelMapper extends BaseMapper<Channel> {

    IPage<Channel> selectChannelPage(
            Page<Channel> page,
            @Param("channelCode") String channelCode,
            @Param("channelName") String channelName,
            @Param("channelType") String channelType,
            @Param("dockingStatus") Integer dockingStatus,
            @Param("status") Integer status
    );
}
