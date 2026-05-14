package com.platform.module.crm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.crm.entity.CustomerVisit;

/**
 * 客户拜访记录服务接口
 */
public interface CustomerVisitService extends IService<CustomerVisit> {

    /** 分页查询拜访记录 */
    IPage<CustomerVisit> pageList(Page<CustomerVisit> page, Long customerId,
                                   Integer visitType, Integer status, String visitor);

    /** 创建拜访计划/记录 */
    Long createVisit(CustomerVisit visit);

    /** 完成拜访（更新状态+记录内容） */
    boolean completeVisit(CustomerVisit visit);

    /** 取消拜访 */
    boolean cancelVisit(Long id, String reason);

    /** 统计某客户拜访次数 */
    long countByCustomerId(Long customerId);
}
