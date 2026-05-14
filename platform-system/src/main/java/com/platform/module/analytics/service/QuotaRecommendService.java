package com.platform.module.analytics.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.platform.module.analytics.entity.AnalyticsQuotaRecommend;
import com.platform.module.analytics.mapper.QuotaRecommendMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * D4 配额智能推荐 Service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuotaRecommendService {

    private final QuotaRecommendMapper mapper;

    /**
     * 查询推荐列表（支持按状态、节日代码过滤）
     */
    public List<AnalyticsQuotaRecommend> list(String status, String festivalCode) {
        LambdaQueryWrapper<AnalyticsQuotaRecommend> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(AnalyticsQuotaRecommend::getStatus, status);
        }
        if (StringUtils.hasText(festivalCode)) {
            wrapper.eq(AnalyticsQuotaRecommend::getFestivalCode, festivalCode);
        }
        wrapper.orderByAsc(AnalyticsQuotaRecommend::getStatus)
               .orderByDesc(AnalyticsQuotaRecommend::getConfidence);
        return mapper.selectList(wrapper);
    }

    /**
     * 确认执行推荐：状态 PENDING → APPROVED，更新配额
     */
    public boolean approve(Long id, String operatorName, String remark) {
        AnalyticsQuotaRecommend rec = mapper.selectById(id);
        if (rec == null) {
            throw new RuntimeException("推荐记录不存在: id=" + id);
        }
        if (!"PENDING".equals(rec.getStatus())) {
            throw new RuntimeException("当前状态不允许确认: " + rec.getStatus());
        }
        rec.setStatus("APPROVED");
        rec.setOperatorName(operatorName);
        rec.setOperatorRemark(remark);
        rec.setUpdateTime(LocalDateTime.now());
        mapper.updateById(rec);
        log.info("D4 quota recommend approved: id={}, activity={}, quota {} -> {}",
                id, rec.getActivityName(), rec.getCurrentQuota(), rec.getRecommendedQuota());
        return true;
    }

    /**
     * 拒绝推荐：状态 PENDING → REJECTED
     */
    public boolean reject(Long id, String operatorName, String remark) {
        AnalyticsQuotaRecommend rec = mapper.selectById(id);
        if (rec == null) {
            throw new RuntimeException("推荐记录不存在: id=" + id);
        }
        if (!"PENDING".equals(rec.getStatus())) {
            throw new RuntimeException("当前状态不允许拒绝: " + rec.getStatus());
        }
        rec.setStatus("REJECTED");
        rec.setOperatorName(operatorName);
        rec.setOperatorRemark(remark);
        rec.setUpdateTime(LocalDateTime.now());
        mapper.updateById(rec);
        log.info("D4 quota recommend rejected: id={}, activity={}", id, rec.getActivityName());
        return true;
    }
}
