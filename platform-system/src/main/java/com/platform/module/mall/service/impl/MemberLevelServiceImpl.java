package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.mall.entity.MemberLevel;
import com.platform.module.mall.mapper.MemberLevelMapper;
import com.platform.module.mall.service.MemberLevelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 会员等级 Service 实现类
 */
@Slf4j
@Service
public class MemberLevelServiceImpl extends ServiceImpl<MemberLevelMapper, MemberLevel> implements MemberLevelService {

    @Override
    public void create(MemberLevel memberLevel) {
        // 校验等级代码是否已存在
        LambdaQueryWrapper<MemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberLevel::getLevelCode, memberLevel.getLevelCode());
        if (baseMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("等级代码已存在");
        }
        
        baseMapper.insert(memberLevel);
    }

    @Override
    public void update(MemberLevel memberLevel) {
        MemberLevel existing = baseMapper.selectById(memberLevel.getId());
        if (existing == null) {
            throw new BusinessException("会员等级不存在");
        }
        
        baseMapper.updateById(memberLevel);
    }

    @Override
    public void delete(Long id) {
        MemberLevel memberLevel = baseMapper.selectById(id);
        if (memberLevel == null) {
            throw new BusinessException("会员等级不存在");
        }
        
        baseMapper.deleteById(id);
    }

    @Override
    public MemberLevel getById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public Page<MemberLevel> page(Long current, Long size, String levelName, Integer status) {
        Page<MemberLevel> page = new Page<>(current, size);
        LambdaQueryWrapper<MemberLevel> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(levelName)) {
            wrapper.like(MemberLevel::getLevelName, levelName);
        }
        if (status != null) {
            wrapper.eq(MemberLevel::getStatus, status);
        }
        
        wrapper.orderByAsc(MemberLevel::getMinPoints);
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public MemberLevel getByLevel(String levelCode) {
        LambdaQueryWrapper<MemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberLevel::getLevelCode, levelCode)
               .eq(MemberLevel::getStatus, 1);
        return baseMapper.selectOne(wrapper);
    }

    @Override
    public MemberLevel getLevelByPoints(Integer points) {
        LambdaQueryWrapper<MemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberLevel::getStatus, 1)
               .le(MemberLevel::getMinPoints, points)
               .orderByDesc(MemberLevel::getMinPoints)
               .last("LIMIT 1");
        return baseMapper.selectOne(wrapper);
    }

    @Override
    public List<MemberLevel> getActiveList() {
        LambdaQueryWrapper<MemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberLevel::getStatus, 1)
               .orderByAsc(MemberLevel::getMinPoints);
        return baseMapper.selectList(wrapper);
    }
}
