package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.common.exception.BusinessException;
import com.platform.module.mall.entity.CouponTemplate;
import com.platform.module.mall.mapper.CouponTemplateMapper;
import com.platform.module.mall.service.CouponTemplateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 优惠券模板 Service 实现类
 */
@Slf4j
@Service
public class CouponTemplateServiceImpl extends ServiceImpl<CouponTemplateMapper, CouponTemplate> implements CouponTemplateService {

    @Override
    public void create(CouponTemplate couponTemplate) {
        baseMapper.insert(couponTemplate);
    }

    @Override
    public void update(CouponTemplate couponTemplate) {
        CouponTemplate existing = baseMapper.selectById(couponTemplate.getId());
        if (existing == null) {
            throw new BusinessException("优惠券模板不存在");
        }
        
        baseMapper.updateById(couponTemplate);
    }

    @Override
    public void delete(Long id) {
        CouponTemplate couponTemplate = baseMapper.selectById(id);
        if (couponTemplate == null) {
            throw new BusinessException("优惠券模板不存在");
        }
        
        baseMapper.deleteById(id);
    }

    @Override
    public CouponTemplate getById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public Page<CouponTemplate> page(Long current, Long size, String couponName, String couponType, Integer status) {
        Page<CouponTemplate> page = new Page<>(current, size);
        LambdaQueryWrapper<CouponTemplate> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(couponName)) {
            wrapper.like(CouponTemplate::getCouponName, couponName);
        }
        if (StringUtils.hasText(couponType)) {
            wrapper.eq(CouponTemplate::getCouponType, couponType);
        }
        if (status != null) {
            wrapper.eq(CouponTemplate::getStatus, status);
        }
        
        wrapper.orderByDesc(CouponTemplate::getCreateTime);
        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public List<CouponTemplate> getByPoints(Integer points) {
        LambdaQueryWrapper<CouponTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CouponTemplate::getStatus, 1)
               .eq(CouponTemplate::getCouponType, "EXCHANGE")
               .le(CouponTemplate::getExchangePoints, points)
               .gt(CouponTemplate::getExchangePoints, 0)
               .orderByDesc(CouponTemplate::getExchangePoints);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<CouponTemplate> getAvailableList() {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<CouponTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CouponTemplate::getStatus, 1)
               .le(CouponTemplate::getStartTime, now)
               .ge(CouponTemplate::getEndTime, now)
               .orderByDesc(CouponTemplate::getDiscountAmount);
        return baseMapper.selectList(wrapper);
    }
}
