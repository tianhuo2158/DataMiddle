package com.platform.module.crm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.crm.entity.CrmSyncLog;
import com.platform.module.crm.entity.CustomerProfile;
import com.platform.module.crm.mapper.CrmSyncLogMapper;
import com.platform.module.crm.mapper.CustomerProfileMapper;
import com.platform.module.crm.service.CustomerProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

/**
 * 客户画像服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerProfileServiceImpl extends ServiceImpl<CustomerProfileMapper, CustomerProfile>
        implements CustomerProfileService {

    private final CrmSyncLogMapper syncLogMapper;

    @Override
    public CustomerProfile getByCustomerId(Long customerId) {
        return getOne(new LambdaQueryWrapper<CustomerProfile>()
                .eq(CustomerProfile::getCustomerId, customerId));
    }

    @Override
    public IPage<CustomerProfile> pageList(Page<CustomerProfile> page, String customerLevel, String keyword) {
        LambdaQueryWrapper<CustomerProfile> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(customerLevel)) {
            wrapper.eq(CustomerProfile::getCustomerLevel, customerLevel);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(CustomerProfile::getCustomerCode, keyword)
                    .or().like(CustomerProfile::getTags, keyword));
        }
        wrapper.orderByDesc(CustomerProfile::getRfmScore);
        return page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerProfile refreshProfile(Long customerId) {
        CustomerProfile profile = getByCustomerId(customerId);
        if (profile == null) {
            profile = new CustomerProfile();
            profile.setCustomerId(customerId);
            profile.setOrderCount(0);
            profile.setTotalAmount(BigDecimal.ZERO);
            profile.setAvgOrderAmount(BigDecimal.ZERO);
            profile.setRfmScore(BigDecimal.ZERO);
            profile.setCustomerLevel("D");
        }
        // 重新计算RFM评分
        recalculateRfm(profile);
        saveOrUpdate(profile);
        return profile;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfileByOrder(Long customerId, String orderNo,
                                      BigDecimal orderAmount, String categoryCode) {
        CustomerProfile profile = getByCustomerId(customerId);
        if (profile == null) {
            profile = new CustomerProfile();
            profile.setCustomerId(customerId);
            profile.setOrderCount(0);
            profile.setTotalAmount(BigDecimal.ZERO);
            profile.setAvgOrderAmount(BigDecimal.ZERO);
            profile.setRfmScore(BigDecimal.ZERO);
            profile.setCustomerLevel("D");
        }

        String beforeJson = buildProfileJson(profile);

        // 更新订单统计
        profile.setLastOrderTime(LocalDateTime.now());
        profile.setOrderCount(profile.getOrderCount() + 1);
        profile.setTotalAmount(profile.getTotalAmount().add(orderAmount));
        profile.setAvgOrderAmount(
                profile.getTotalAmount().divide(
                        BigDecimal.valueOf(profile.getOrderCount()), 2, RoundingMode.HALF_UP));

        // 更新品类偏好（简单逻辑：记录最新品类）
        if (StringUtils.hasText(categoryCode)) {
            profile.setTopCategory(categoryCode);
        }

        // 重新计算RFM
        recalculateRfm(profile);

        saveOrUpdate(profile);

        // 记录同步日志
        CrmSyncLog syncLog = new CrmSyncLog();
        syncLog.setSyncType("ORDER_TO_PROFILE");
        syncLog.setCustomerId(customerId);
        syncLog.setOrderNo(orderNo);
        syncLog.setBeforeData(beforeJson);
        syncLog.setAfterData(buildProfileJson(profile));
        syncLog.setStatus(1);
        syncLogMapper.insert(syncLog);

        log.info("[CRM] Profile updated for customerId={}, orderNo={}, newLevel={}",
                customerId, orderNo, profile.getCustomerLevel());
    }

    @Override
    public Map<String, Long> countByLevel() {
        Map<String, Long> result = new HashMap<>();
        for (String level : new String[]{"S", "A", "B", "C", "D"}) {
            long count = count(new LambdaQueryWrapper<CustomerProfile>()
                    .eq(CustomerProfile::getCustomerLevel, level));
            result.put(level, count);
        }
        return result;
    }

    // ---- 内部工具方法 ----

    /**
     * 重新计算RFM评分并设置等级
     * R(近度): 最近下单距今天数越少越高，满分40
     * F(频度): 订单数越多越高，满分30
     * M(金额): 累计消费越高越高，满分30
     */
    private void recalculateRfm(CustomerProfile profile) {
        double rScore = 0;
        double fScore = 0;
        double mScore = 0;

        // R分 (0-40)
        if (profile.getLastOrderTime() != null) {
            long daysSinceLast = ChronoUnit.DAYS.between(profile.getLastOrderTime(), LocalDateTime.now());
            if (daysSinceLast <= 7)       rScore = 40;
            else if (daysSinceLast <= 30) rScore = 35;
            else if (daysSinceLast <= 90) rScore = 25;
            else if (daysSinceLast <= 180)rScore = 15;
            else                          rScore = 5;
        }

        // F分 (0-30)
        int orderCount = profile.getOrderCount() != null ? profile.getOrderCount() : 0;
        if      (orderCount >= 50) fScore = 30;
        else if (orderCount >= 20) fScore = 25;
        else if (orderCount >= 10) fScore = 20;
        else if (orderCount >= 5)  fScore = 15;
        else if (orderCount >= 1)  fScore = 8;

        // M分 (0-30)
        BigDecimal total = profile.getTotalAmount() != null ? profile.getTotalAmount() : BigDecimal.ZERO;
        if      (total.compareTo(new BigDecimal("500000")) >= 0) mScore = 30;
        else if (total.compareTo(new BigDecimal("200000")) >= 0) mScore = 25;
        else if (total.compareTo(new BigDecimal("100000")) >= 0) mScore = 20;
        else if (total.compareTo(new BigDecimal("50000"))  >= 0) mScore = 15;
        else if (total.compareTo(new BigDecimal("10000"))  >= 0) mScore = 8;
        else                                                      mScore = 2;

        double totalScore = rScore + fScore + mScore;
        profile.setRfmScore(BigDecimal.valueOf(totalScore).setScale(2, RoundingMode.HALF_UP));

        // 定级
        if      (totalScore >= 85) profile.setCustomerLevel("S");
        else if (totalScore >= 70) profile.setCustomerLevel("A");
        else if (totalScore >= 50) profile.setCustomerLevel("B");
        else if (totalScore >= 30) profile.setCustomerLevel("C");
        else                       profile.setCustomerLevel("D");
    }

    private String buildProfileJson(CustomerProfile p) {
        return String.format(
                "{\"level\":\"%s\",\"score\":%.2f,\"orderCount\":%d,\"totalAmount\":%.2f}",
                p.getCustomerLevel() != null ? p.getCustomerLevel() : "D",
                p.getRfmScore() != null ? p.getRfmScore().doubleValue() : 0,
                p.getOrderCount() != null ? p.getOrderCount() : 0,
                p.getTotalAmount() != null ? p.getTotalAmount().doubleValue() : 0);
    }
}
