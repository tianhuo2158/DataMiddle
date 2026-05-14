package com.platform.module.sales.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.sales.entity.SalesDelivery;
import com.platform.module.sales.entity.SalesDeliveryTrack;
import com.platform.module.sales.mapper.SalesDeliveryMapper;
import com.platform.module.sales.mapper.SalesDeliveryTrackMapper;
import com.platform.module.sales.service.SalesDeliveryTrackService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售发货物流轨迹Service实现类
 *
 * @author platform
 * @since 2026-02-10
 */
@Service
public class SalesDeliveryTrackServiceImpl extends ServiceImpl<SalesDeliveryTrackMapper, SalesDeliveryTrack> implements SalesDeliveryTrackService {

    @Resource
    private SalesDeliveryMapper salesDeliveryMapper;

    @Override
    public List<SalesDeliveryTrack> listByDeliveryId(Long deliveryId) {
        LambdaQueryWrapper<SalesDeliveryTrack> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SalesDeliveryTrack::getDeliveryId, deliveryId);
        wrapper.orderByDesc(SalesDeliveryTrack::getTrackTime);
        return list(wrapper);
    }

    @Override
    public boolean syncLogisticsStatus(Long deliveryId) {
        // 查询发货单信息
        SalesDelivery delivery = salesDeliveryMapper.selectById(deliveryId);
        if (delivery == null) {
            return false;
        }

        // TODO: 调用第三方物流API获取最新轨迹
        // 这里模拟添加一条新轨迹
        SalesDeliveryTrack track = new SalesDeliveryTrack();
        track.setDeliveryId(deliveryId);
        track.setTrackTime(LocalDateTime.now());
        track.setTrackStatus("运输中");
        track.setTrackLocation("同步位置");
        track.setTrackInfo("物流状态已同步更新");
        track.setOperator("SYSTEM_SYNC");
        
        return save(track);
    }

    @Override
    public SalesDeliveryTrack getLatestTrack(Long deliveryId) {
        LambdaQueryWrapper<SalesDeliveryTrack> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SalesDeliveryTrack::getDeliveryId, deliveryId);
        wrapper.orderByDesc(SalesDeliveryTrack::getTrackTime);
        wrapper.last("LIMIT 1");
        return getOne(wrapper);
    }
}
