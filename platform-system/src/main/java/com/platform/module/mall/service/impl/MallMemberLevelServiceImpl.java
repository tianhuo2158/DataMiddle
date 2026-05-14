package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.MallMemberLevel;
import com.platform.module.mall.mapper.MallMemberLevelMapper;
import com.platform.module.mall.service.IMallMemberLevelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Member Level Service Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallMemberLevelServiceImpl implements IMallMemberLevelService {

    private final MallMemberLevelMapper memberLevelMapper;

    @Override
    public List<MallMemberLevel> getAllLevels() {
        LambdaQueryWrapper<MallMemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberLevel::getStatus, 1)
               .orderByAsc(MallMemberLevel::getLevel);
        return memberLevelMapper.selectList(wrapper);
    }

    @Override
    public MallMemberLevel getLevelByCode(String levelCode) {
        LambdaQueryWrapper<MallMemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberLevel::getLevelCode, levelCode)
               .eq(MallMemberLevel::getStatus, 1);
        return memberLevelMapper.selectOne(wrapper);
    }

    @Override
    public MallMemberLevel getLevelByPoints(Integer points) {
        LambdaQueryWrapper<MallMemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MallMemberLevel::getStatus, 1)
               .le(MallMemberLevel::getMinPoints, points)
               .and(w -> w.isNull(MallMemberLevel::getMaxPoints)
                          .or()
                          .ge(MallMemberLevel::getMaxPoints, points))
               .orderByDesc(MallMemberLevel::getLevel)
               .last("LIMIT 1");
        return memberLevelMapper.selectOne(wrapper);
    }

    @Override
    public MallMemberLevel getById(Long id) {
        return memberLevelMapper.selectById(id);
    }

    @Override
    public Page<MallMemberLevel> page(Integer pageNum, Integer pageSize, String levelName) {
        Page<MallMemberLevel> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<MallMemberLevel> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(levelName)) {
            wrapper.like(MallMemberLevel::getLevelName, levelName);
        }
        
        wrapper.orderByAsc(MallMemberLevel::getLevel);
        return memberLevelMapper.selectPage(page, wrapper);
    }

    @Override
    public boolean create(MallMemberLevel level) {
        return memberLevelMapper.insert(level) > 0;
    }

    @Override
    public boolean update(MallMemberLevel level) {
        return memberLevelMapper.updateById(level) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return memberLevelMapper.deleteById(id) > 0;
    }
}
