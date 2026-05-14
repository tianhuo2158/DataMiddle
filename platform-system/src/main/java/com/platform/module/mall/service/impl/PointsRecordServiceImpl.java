package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.PointsRecord;
import com.platform.module.mall.mapper.PointsRecordMapper;
import com.platform.module.mall.service.PointsRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 积分明细 Service 实现类
 */
@Slf4j
@Service
public class PointsRecordServiceImpl extends ServiceImpl<PointsRecordMapper, PointsRecord> implements PointsRecordService {

    @Override
    public void create(PointsRecord pointsRecord) {
        baseMapper.insert(pointsRecord);
    }

    @Override
    public PointsRecord getById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public Page<PointsRecord> pageByUserId(Long current, Long size, Long userId, String changeType) {
        Page<PointsRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<PointsRecord> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(PointsRecord::getUserId, userId);
        if (StringUtils.hasText(changeType)) {
            wrapper.eq(PointsRecord::getRecordType, changeType);
        }
        
        wrapper.orderByDesc(PointsRecord::getCreateTime);
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public Page<PointsRecord> page(Long current, Long size, Long userId, String changeType) {
        Page<PointsRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<PointsRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (userId != null) {
            wrapper.eq(PointsRecord::getUserId, userId);
        }
        if (StringUtils.hasText(changeType)) {
            wrapper.eq(PointsRecord::getRecordType, changeType);
        }
        
        wrapper.orderByDesc(PointsRecord::getCreateTime);
        return baseMapper.selectPage(page, wrapper);
    }
}
