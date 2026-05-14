package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.mall.entity.GuideStaffOrder;

/**
 * 导购员代客下单记录Service接口
 */
public interface GuideStaffOrderService extends IService<GuideStaffOrder> {

    /** 记录一条代客下单记录 */
    void record(Long staffId, String staffName, String orderNo, Long userId, java.math.BigDecimal orderAmount);
}
