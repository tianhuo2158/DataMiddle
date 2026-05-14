package com.platform.module.masterdata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.masterdata.entity.Channel;
import com.platform.module.masterdata.mapper.ChannelMapper;
import com.platform.module.masterdata.service.ChannelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 渠道主数据 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChannelServiceImpl extends ServiceImpl<ChannelMapper, Channel> implements ChannelService {

    @Override
    public IPage<Channel> pageList(Page<Channel> page, String channelCode, String channelName,
                                    String channelType, Integer dockingStatus, Integer status) {
        LambdaQueryWrapper<Channel> wrapper = new LambdaQueryWrapper<Channel>()
                .like(StringUtils.hasText(channelCode), Channel::getChannelCode, channelCode)
                .like(StringUtils.hasText(channelName), Channel::getChannelName, channelName)
                .eq(StringUtils.hasText(channelType), Channel::getChannelType, channelType)
                .eq(dockingStatus != null, Channel::getDockingStatus, dockingStatus)
                .eq(status != null, Channel::getStatus, status)
                .orderByAsc(Channel::getSortOrder)
                .orderByDesc(Channel::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public List<Channel> listEnabled() {
        return this.list(new LambdaQueryWrapper<Channel>()
                .eq(Channel::getStatus, 1)
                .orderByAsc(Channel::getSortOrder)
                .orderByDesc(Channel::getCreateTime));
    }

    @Override
    public boolean existsByCode(String channelCode, Long excludeId) {
        LambdaQueryWrapper<Channel> wrapper = new LambdaQueryWrapper<Channel>()
                .eq(Channel::getChannelCode, channelCode);
        if (excludeId != null) {
            wrapper.ne(Channel::getId, excludeId);
        }
        return this.count(wrapper) > 0;
    }

    @Override
    public boolean batchUpdateStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) return false;
        Channel update = new Channel();
        update.setStatus(status);
        return this.update(update, new LambdaQueryWrapper<Channel>()
                .in(Channel::getId, ids));
    }

    @Override
    public boolean batchUpdateDockingStatus(List<Long> ids, Integer dockingStatus) {
        if (ids == null || ids.isEmpty()) return false;
        Channel update = new Channel();
        update.setDockingStatus(dockingStatus);
        return this.update(update, new LambdaQueryWrapper<Channel>()
                .in(Channel::getId, ids));
    }

    @Override
    public Map<String, Long> countByType() {
        Map<String, Long> result = new HashMap<>();
        result.put("OFFLINE", this.count(new LambdaQueryWrapper<Channel>().eq(Channel::getChannelType, "OFFLINE")));
        result.put("ONLINE", this.count(new LambdaQueryWrapper<Channel>().eq(Channel::getChannelType, "ONLINE")));
        return result;
    }

    @Override
    public Map<String, Long> countByDockingStatus() {
        Map<String, Long> result = new HashMap<>();
        result.put("docked", this.count(new LambdaQueryWrapper<Channel>().eq(Channel::getDockingStatus, 1)));
        result.put("undocked", this.count(new LambdaQueryWrapper<Channel>().eq(Channel::getDockingStatus, 0)));
        result.put("total", this.count());
        return result;
    }
}
