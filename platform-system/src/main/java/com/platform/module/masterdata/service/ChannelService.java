package com.platform.module.masterdata.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.masterdata.entity.Channel;

import java.util.List;
import java.util.Map;

/**
 * 渠道主数据 Service 接口
 */
public interface ChannelService extends IService<Channel> {

    /** 分页查询渠道列表 */
    IPage<Channel> pageList(Page<Channel> page, String channelCode, String channelName,
                             String channelType, Integer dockingStatus, Integer status);

    /** 查询所有启用的渠道（供下拉选择使用） */
    List<Channel> listEnabled();

    /** 校验渠道编码是否已存在 */
    boolean existsByCode(String channelCode, Long excludeId);

    /** 批量修改状态 */
    boolean batchUpdateStatus(List<Long> ids, Integer status);

    /** 批量修改对接状态 */
    boolean batchUpdateDockingStatus(List<Long> ids, Integer dockingStatus);

    /** 按类型统计渠道数量 */
    Map<String, Long> countByType();

    /** 按对接状态统计 */
    Map<String, Long> countByDockingStatus();
}
