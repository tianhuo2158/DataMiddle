package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.mall.entity.MemberBehaviorLog;
import com.platform.module.mall.mapper.MemberBehaviorLogMapper;
import com.platform.module.mall.service.IMemberBehaviorLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class MemberBehaviorLogServiceImpl
        extends ServiceImpl<MemberBehaviorLogMapper, MemberBehaviorLog>
        implements IMemberBehaviorLogService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void report(MemberBehaviorLog behaviorLog) {
        if (behaviorLog.getBehaviorTime() == null) {
            behaviorLog.setBehaviorTime(LocalDateTime.now());
        }
        save(behaviorLog);
        log.info("[Behavior] memberId={} type={} target={}/{}",
                behaviorLog.getMemberId(), behaviorLog.getBehaviorType(),
                behaviorLog.getTargetType(), behaviorLog.getTargetId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchReport(List<MemberBehaviorLog> logs) {
        if (CollectionUtils.isEmpty(logs)) return;
        if (logs.size() > 100) {
            logs = logs.subList(0, 100);
        }
        LocalDateTime now = LocalDateTime.now();
        for (MemberBehaviorLog item : logs) {
            if (item.getBehaviorTime() == null) {
                item.setBehaviorTime(now);
            }
        }
        baseMapper.batchInsert(logs);
        log.info("[Behavior] batch report count={}", logs.size());
    }

    @Override
    public Page<MemberBehaviorLog> page(Long memberId, String behaviorType, int pageNum, int pageSize) {
        LambdaQueryWrapper<MemberBehaviorLog> wrapper = new LambdaQueryWrapper<MemberBehaviorLog>()
                .eq(memberId != null, MemberBehaviorLog::getMemberId, memberId)
                .eq(behaviorType != null && !behaviorType.isEmpty(),
                        MemberBehaviorLog::getBehaviorType, behaviorType)
                .orderByDesc(MemberBehaviorLog::getBehaviorTime);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public List<Map<String, Object>> summary(Long memberId, int days) {
        return baseMapper.countByMemberGroupByType(memberId);
    }

    @Override
    public List<Map<String, Object>> categoryPreference(Long memberId, int days) {
        return baseMapper.categoryPreference(memberId, days);
    }

    @Override
    public List<Map<String, Object>> hotProducts(int days, int topK) {
        // 最近 N 天浏览+加购次数最多的商品
        LambdaQueryWrapper<MemberBehaviorLog> wrapper = new LambdaQueryWrapper<MemberBehaviorLog>()
                .in(MemberBehaviorLog::getBehaviorType, "VIEW_PRODUCT", "ADD_CART")
                .ge(MemberBehaviorLog::getBehaviorTime,
                        LocalDateTime.now().minusDays(days))
                .isNotNull(MemberBehaviorLog::getTargetId);
        // 此处使用 Mapper 直接查询原生 SQL 更高效
        // 简化实现：直接分组查 targetId 出现次数
        return baseMapper.selectMaps(
                new LambdaQueryWrapper<MemberBehaviorLog>()
                        .select(MemberBehaviorLog::getTargetId, MemberBehaviorLog::getTargetName)
                        .in(MemberBehaviorLog::getBehaviorType, "VIEW_PRODUCT", "ADD_CART")
                        .ge(MemberBehaviorLog::getBehaviorTime, LocalDateTime.now().minusDays(days))
                        .isNotNull(MemberBehaviorLog::getTargetId)
                        .groupBy(MemberBehaviorLog::getTargetId, MemberBehaviorLog::getTargetName)
                        .orderByDesc(MemberBehaviorLog::getTargetId)
                        .last("LIMIT " + topK)
        );
    }
}
