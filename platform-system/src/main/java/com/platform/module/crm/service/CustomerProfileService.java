package com.platform.module.crm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.crm.entity.CustomerProfile;

/**
 * 客户画像服务接口
 */
public interface CustomerProfileService extends IService<CustomerProfile> {

    /** 根据客户ID获取画像（不存在则返回null） */
    CustomerProfile getByCustomerId(Long customerId);

    /** 分页查询客户画像列表 */
    IPage<CustomerProfile> pageList(Page<CustomerProfile> page, String customerLevel, String keyword);

    /** 手动刷新客户画像（重新计算RFM） */
    CustomerProfile refreshProfile(Long customerId);

    /** 按订单数据更新画像（内部调用） */
    void updateProfileByOrder(Long customerId, String orderNo,
                               java.math.BigDecimal orderAmount, String categoryCode);

    /** 统计各等级客户数量 */
    java.util.Map<String, Long> countByLevel();
}
