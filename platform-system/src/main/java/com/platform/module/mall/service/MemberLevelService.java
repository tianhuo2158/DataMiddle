package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.MemberLevel;

import java.math.BigDecimal;
import java.util.List;

/**
 * 会员等级 Service 接口
 */
public interface MemberLevelService {
    
    /**
     * 创建会员等级
     */
    void create(MemberLevel memberLevel);
    
    /**
     * 更新会员等级
     */
    void update(MemberLevel memberLevel);
    
    /**
     * 删除会员等级
     */
    void delete(Long id);
    
    /**
     * 根据ID查询
     */
    MemberLevel getById(Long id);
    
    /**
     * 分页查询
     */
    Page<MemberLevel> page(Long current, Long size, String levelName, Integer status);
    
    /**
     * 根据等级代码查询
     */
    MemberLevel getByLevel(String levelCode);
    
    /**
     * 根据等级代码查询（别名方法）
     */
    default MemberLevel getByLevelCode(String levelCode) {
        return getByLevel(levelCode);
    }
    
    /**
     * 根据积分获取会员等级
     */
    MemberLevel getLevelByPoints(Integer points);
    
    /**
     * 获取所有启用的等级列表
     */
    List<MemberLevel> getActiveList();
}
