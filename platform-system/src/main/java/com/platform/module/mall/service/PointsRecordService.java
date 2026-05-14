package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.PointsRecord;

/**
 * 积分明细 Service 接口
 */
public interface PointsRecordService {
    
    /**
     * 创建积分记录
     */
    void create(PointsRecord pointsRecord);
    
    /**
     * 根据ID查询
     */
    PointsRecord getById(Long id);
    
    /**
     * 分页查询用户积分记录
     */
    Page<PointsRecord> pageByUserId(Long current, Long size, Long userId, String changeType);
    
    /**
     * 分页查询所有记录
     */
    Page<PointsRecord> page(Long current, Long size, Long userId, String changeType);
}
