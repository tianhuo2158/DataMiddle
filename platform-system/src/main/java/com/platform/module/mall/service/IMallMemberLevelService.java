package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.MallMemberLevel;

import java.util.List;

/**
 * Member Level Service
 */
public interface IMallMemberLevelService {
    
    /**
     * Get all levels (ordered by level)
     */
    List<MallMemberLevel> getAllLevels();
    
    /**
     * Get level by code
     */
    MallMemberLevel getLevelByCode(String levelCode);
    
    /**
     * Get level by points (auto upgrade)
     */
    MallMemberLevel getLevelByPoints(Integer points);
    
    /**
     * Get level by ID
     */
    MallMemberLevel getById(Long id);
    
    /**
     * Paginated query
     */
    Page<MallMemberLevel> page(Integer pageNum, Integer pageSize, String levelName);
    
    /**
     * Create level
     */
    boolean create(MallMemberLevel level);
    
    /**
     * Update level
     */
    boolean update(MallMemberLevel level);
    
    /**
     * Delete level
     */
    boolean deleteById(Long id);
}
