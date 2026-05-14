package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.platform.module.mall.entity.MallMember;
import com.platform.module.mall.entity.MallOrder;
import com.platform.module.mall.entity.MemberTag;
import com.platform.module.mall.entity.MemberTagRelation;
import com.platform.module.mall.mapper.MallMemberMapper;
import com.platform.module.mall.mapper.MallOrderMapper;
import com.platform.module.mall.mapper.MemberTagMapper;
import com.platform.module.mall.mapper.MemberTagRelationMapper;
import com.platform.module.mall.service.IMemberTagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberTagServiceImpl implements IMemberTagService {

    private final MemberTagMapper tagMapper;
    private final MemberTagRelationMapper relationMapper;
    private final MallMemberMapper memberMapper;
    private final MallOrderMapper orderMapper;

    // ===== 标签定义管理 =====

    @Override
    public List<MemberTag> getAllTags() {
        return tagMapper.selectList(new LambdaQueryWrapper<MemberTag>()
                .eq(MemberTag::getIsDeleted, 0)
                .orderByAsc(MemberTag::getSortOrder));
    }

    @Override
    public List<MemberTag> getTagsByLevel(String level) {
        return tagMapper.selectByLevel(level);
    }

    @Override
    @Transactional
    public void createTag(MemberTag tag) {
        // 检查tagCode唯一性
        Long count = tagMapper.selectCount(new LambdaQueryWrapper<MemberTag>()
                .eq(MemberTag::getTagCode, tag.getTagCode())
                .eq(MemberTag::getIsDeleted, 0));
        if (count > 0) {
            throw new RuntimeException("标签编码已存在: " + tag.getTagCode());
        }
        tag.setIsEnabled(1);
        tagMapper.insert(tag);
    }

    @Override
    @Transactional
    public void updateTag(MemberTag tag) {
        tagMapper.updateById(tag);
    }

    @Override
    @Transactional
    public void deleteTag(Long id) {
        tagMapper.deleteById(id);
    }

    // ===== 会员打标 =====

    @Override
    @Transactional
    public void addTag(Long memberId, String tagCode, String tagValue, String source, String operator) {
        // 先移除旧标签（同一tagCode覆盖）
        relationMapper.deleteByMemberAndTag(memberId, tagCode);

        MemberTagRelation rel = new MemberTagRelation();
        rel.setMemberId(memberId);
        rel.setTagCode(tagCode);
        rel.setTagValue(tagValue);
        rel.setSource(source != null ? source : "MANUAL");
        rel.setOperator(operator);
        relationMapper.insert(rel);
    }

    @Override
    @Transactional
    public void removeTag(Long memberId, String tagCode) {
        relationMapper.deleteByMemberAndTag(memberId, tagCode);
    }

    @Override
    public List<MemberTagRelation> getMemberTags(Long memberId) {
        return relationMapper.selectByMemberId(memberId);
    }

    @Override
    public Long countByTag(String tagCode) {
        return relationMapper.countByTagCode(tagCode);
    }

    @Override
    public List<Long> getMemberIdsByTag(String tagCode) {
        return relationMapper.selectMemberIdsByTag(tagCode);
    }

    // ===== 自动打标定时任务 =====

    @Override
    @Scheduled(cron = "0 0 3 * * ?") // 每天凌晨3点
    public void autoTagging() {
        log.info("开始自动打标任务...");

        // 1. 获取最近30天有行为的会员ID（近期下单）
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        List<Long> activeMemberIds = orderMapper.selectList(
                new LambdaQueryWrapper<MallOrder>()
                        .ge(MallOrder::getCreateTime, thirtyDaysAgo)
                        .select(MallOrder::getUserId))
                .stream().map(MallOrder::getUserId).distinct().collect(Collectors.toList());

        if (activeMemberIds.isEmpty()) {
            log.info("无活跃会员，跳过自动打标");
            return;
        }

        log.info("活跃会员数: {}", activeMemberIds.size());

        // 2. 批量计算各类标签
        batchUpdateConsumptionTag(activeMemberIds);
        batchUpdateRfmTag(activeMemberIds);
        batchUpdateLifecycleTag(activeMemberIds);

        // 3. 每周日更新节日偏好
        if (LocalDate.now().getDayOfWeek() == DayOfWeek.SUNDAY) {
            batchUpdateFestivalPreferenceTag();
        }

        log.info("自动打标任务完成");
    }

    @Override
    public void batchUpdateConsumptionTag(List<Long> memberIds) {
        LocalDateTime ninetyDaysAgo = LocalDateTime.now().minusDays(90);
        for (Long memberId : memberIds) {
            // 统计近90天消费金额
            List<MallOrder> recentOrders = orderMapper.selectList(
                    new LambdaQueryWrapper<MallOrder>()
                            .eq(MallOrder::getUserId, memberId)
                            .ge(MallOrder::getCreateTime, ninetyDaysAgo)
                            .eq(MallOrder::getStatus, "COMPLETED"));

            BigDecimal total = recentOrders.stream()
                    .map(MallOrder::getPayAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            String tagValue;
            if (total.compareTo(new BigDecimal("1500")) >= 0) {
                tagValue = "HIGH";
            } else if (total.compareTo(new BigDecimal("500")) >= 0) {
                tagValue = "MID";
            } else {
                tagValue = "LOW";
            }
            addTag(memberId, "CONSUMPTION_LEVEL", tagValue, "AUTO", "SYSTEM");
        }
        log.info("消费能力标签更新完成，处理会员数: {}", memberIds.size());
    }

    @Override
    public void batchUpdateRfmTag(List<Long> memberIds) {
        LocalDateTime ninetyDaysAgo = LocalDateTime.now().minusDays(90);
        for (Long memberId : memberIds) {
            List<MallOrder> orders = orderMapper.selectList(
                    new LambdaQueryWrapper<MallOrder>()
                            .eq(MallOrder::getUserId, memberId)
                            .ge(MallOrder::getCreateTime, ninetyDaysAgo)
                            .in(MallOrder::getStatus, "PAID", "SHIPPED", "COMPLETED"));

            // R：最近购买距今天数
            int rDays = orders.isEmpty() ? 999 :
                    (int) java.time.Duration.between(
                            orders.stream().map(MallOrder::getCreateTime).max(LocalDateTime::compareTo).orElse(LocalDateTime.now().minusDays(999)),
                            LocalDateTime.now()).toDays();

            // F：购买频次
            int frequency = orders.size();

            // M：消费金额
            BigDecimal monetary = orders.stream()
                    .map(MallOrder::getPayAmount).filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 综合评分
            String rfmLevel;
            if (rDays <= 30 && frequency >= 3 && monetary.compareTo(new BigDecimal("500")) >= 0) {
                rfmLevel = "VIP";
            } else if (rDays <= 60 && frequency >= 2) {
                rfmLevel = "GROWTH";
            } else if (rDays <= 90) {
                rfmLevel = "NORMAL";
            } else if (rDays <= 180) {
                rfmLevel = "SLEEP";
            } else {
                rfmLevel = "LOST";
            }
            addTag(memberId, "RFM_LEVEL", rfmLevel, "AUTO", "SYSTEM");
        }
        log.info("RFM标签更新完成，处理会员数: {}", memberIds.size());
    }

    @Override
    public void batchUpdateLifecycleTag(List<Long> memberIds) {
        for (Long memberId : memberIds) {
            MallMember member = memberMapper.selectById(memberId);
            if (member == null) continue;

            long daysSinceRegister = java.time.Duration.between(
                    member.getCreateTime(), LocalDateTime.now()).toDays();
            long daysSinceLastOrder = member.getLastLoginTime() != null ?
                    java.time.Duration.between(member.getLastLoginTime(), LocalDateTime.now()).toDays() : 9999;

            String lifecycle;
            if (daysSinceRegister <= 30) {
                lifecycle = "NEW";
            } else if (daysSinceRegister <= 90 && daysSinceLastOrder <= 30) {
                lifecycle = "GROWING";
            } else if (daysSinceLastOrder <= 60) {
                lifecycle = "MATURE";
            } else if (daysSinceLastOrder <= 180) {
                lifecycle = "SLEEP";
            } else {
                lifecycle = "LOST";
            }
            // 1. 写标签关系表
            addTag(memberId, "LIFECYCLE", lifecycle, "AUTO", "SYSTEM");

            // 2. 同步写入 mall_user.life_cycle_status 字段（全域会员扩展）
            memberMapper.update(null, new LambdaUpdateWrapper<MallMember>()
                    .eq(MallMember::getId, memberId)
                    .set(MallMember::getLifeCycleStatus, lifecycle));
        }
        log.info("生命周期标签更新完成，处理会员数: {}", memberIds.size());
    }

    @Override
    public void batchUpdateFestivalPreferenceTag() {
        // 近3年古尔邦节、藏历新年、火把节等时段下单的会员打上节日偏好标签
        // 节日时间窗口（简化：通过订单create_time月份判断）
        Map<String, int[]> festivalMonths = new HashMap<>();
        festivalMonths.put("GURBAN_HIGH_INTENT", new int[]{5, 6, 7});     // 5-7月
        festivalMonths.put("TIBETAN_NY_HIGH_INTENT", new int[]{1, 2, 3}); // 1-3月
        festivalMonths.put("TORCH_HIGH_INTENT", new int[]{7, 8});         // 7-8月

        LocalDateTime threeYearsAgo = LocalDateTime.now().minusYears(3);
        List<MallOrder> historicOrders = orderMapper.selectList(
                new LambdaQueryWrapper<MallOrder>()
                        .ge(MallOrder::getCreateTime, threeYearsAgo)
                        .in(MallOrder::getStatus, "PAID", "SHIPPED", "COMPLETED"));

        // 统计各会员节日期间下单次数
        Map<Long, Map<String, Integer>> memberFestivalCount = new HashMap<>();
        for (MallOrder order : historicOrders) {
            int month = order.getCreateTime().getMonthValue();
            for (Map.Entry<String, int[]> entry : festivalMonths.entrySet()) {
                for (int m : entry.getValue()) {
                    if (m == month) {
                        memberFestivalCount
                                .computeIfAbsent(order.getUserId(), k -> new HashMap<>())
                                .merge(entry.getKey(), 1, Integer::sum);
                    }
                }
            }
        }

        // 节日期间下单≥2次，打上高意向标签
        for (Map.Entry<Long, Map<String, Integer>> entry : memberFestivalCount.entrySet()) {
            Long memberId = entry.getKey();
            for (Map.Entry<String, Integer> tagCount : entry.getValue().entrySet()) {
                if (tagCount.getValue() >= 2) {
                    addTag(memberId, tagCount.getKey(), "HIGH", "AUTO", "SYSTEM");
                }
            }
        }
        log.info("节日偏好标签更新完成");
    }

    @Override
    public List<Map<String, Object>> getTagStatistics() {
        List<MemberTag> tags = getAllTags();
        List<Map<String, Object>> result = new ArrayList<>();
        for (MemberTag tag : tags) {
            Map<String, Object> item = new HashMap<>();
            item.put("tagCode", tag.getTagCode());
            item.put("tagName", tag.getTagName());
            item.put("tagLevel", tag.getTagLevel());
            item.put("tagCategory", tag.getTagCategory());
            item.put("tagColor", tag.getTagColor());
            item.put("memberCount", relationMapper.countByTagCode(tag.getTagCode()));
            result.add(item);
        }
        return result;
    }
}
