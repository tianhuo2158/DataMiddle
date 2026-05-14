package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.MemberPoints;

/**
 * 会员积分 Service 接口
 */
public interface MemberPointsService {
    
    /**
     * 根据用户ID查询积分
     */
    MemberPoints getByUserId(Long userId);
    
    /**
     * 增加积分
     */
    void addPoints(Long userId, Integer points, String remark);
    
    /**
     * 扣减积分
     */
    void deductPoints(Long userId, Integer points, String remark);
    
    /**
     * 积分兑换
     */
    void exchange(Long userId, Integer points, String itemName);
    
    /**
     * 升级会员等级
     */
    void upgradeMemberLevel(Long userId);
    
    /**
     * 分页查询
     */
    Page<MemberPoints> page(Long current, Long size, Long userId, String levelCode);
}
