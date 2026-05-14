package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.GuideStaffOrder;
import com.platform.module.mall.mapper.GuideStaffOrderMapper;
import com.platform.module.mall.service.GuideStaffOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 导购员代客下单记录Service实现
 */
@Slf4j
@Service
public class GuideStaffOrderServiceImpl extends ServiceImpl<GuideStaffOrderMapper, GuideStaffOrder>
        implements GuideStaffOrderService {

    @Override
    public void record(Long staffId, String staffName, String orderNo, Long userId, BigDecimal orderAmount) {
        GuideStaffOrder record = new GuideStaffOrder();
        record.setStaffId(staffId);
        record.setStaffName(staffName);
        record.setOrderNo(orderNo);
        record.setUserId(userId);
        record.setOrderAmount(orderAmount != null ? orderAmount : BigDecimal.ZERO);
        record.setCommission(BigDecimal.ZERO);
        try {
            save(record);
        } catch (Exception e) {
            // 记录失败不影响主流程
            log.warn("记录导购员代客下单失败: staffId={}, orderNo={}, err={}", staffId, orderNo, e.getMessage());
        }
    }
}
