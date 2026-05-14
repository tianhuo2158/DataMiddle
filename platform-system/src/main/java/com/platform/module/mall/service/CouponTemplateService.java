package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.CouponTemplate;

import java.math.BigDecimal;
import java.util.List;

/**
 * 优惠券模板 Service 接口
 */
public interface CouponTemplateService {
    
    /**
     * 创建优惠券模板
     */
    void create(CouponTemplate couponTemplate);
    
    /**
     * 更新优惠券模板
     */
    void update(CouponTemplate couponTemplate);
    
    /**
     * 删除优惠券模板
     */
    void delete(Long id);
    
    /**
     * 根据ID查询
     */
    CouponTemplate getById(Long id);
    
    /**
     * 分页查询
     */
    Page<CouponTemplate> page(Long current, Long size, String couponName, String couponType, Integer status);
    
    /**
     * 根据积分查询可兑换的优惠券
     */
    List<CouponTemplate> getByPoints(Integer points);
    
    /**
     * 获取所有可用的优惠券
     */
    List<CouponTemplate> getAvailableList();
}
