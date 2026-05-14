package com.platform.module.mall.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.*;
import com.platform.module.mall.mapper.*;
import com.platform.module.mall.service.IMemberSegmentService;
import com.platform.module.mall.service.UserCouponService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberSegmentServiceImpl implements IMemberSegmentService {

    private final MemberSegmentMapper segmentMapper;
    private final MemberSegmentResultMapper resultMapper;
    private final MemberTagRelationMapper tagRelationMapper;
    private final MallMemberMapper memberMapper;
    private final UserCouponService userCouponService;

    @Override
    @Transactional
    public void create(MemberSegment segment) {
        segment.setStatus(1);
        segment.setEstimatedCount(0);
        segmentMapper.insert(segment);
    }

    @Override
    @Transactional
    public void update(MemberSegment segment) {
        segmentMapper.updateById(segment);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        segmentMapper.deleteById(id);
        resultMapper.deleteBySegment(id);
    }

    @Override
    public Page<MemberSegment> page(int current, int size, String segmentName) {
        LambdaQueryWrapper<MemberSegment> wrapper = new LambdaQueryWrapper<>();
        if (segmentName != null && !segmentName.isEmpty()) {
            wrapper.like(MemberSegment::getSegmentName, segmentName);
        }
        wrapper.eq(MemberSegment::getIsDeleted, 0);
        wrapper.orderByDesc(MemberSegment::getCreateTime);
        return segmentMapper.selectPage(new Page<>(current, size), wrapper);
    }

    @Override
    @Transactional
    public int refreshSegment(Long segmentId) {
        MemberSegment segment = segmentMapper.selectById(segmentId);
        if (segment == null) {
            throw new RuntimeException("分群不存在: " + segmentId);
        }

        // 解析规则并计算符合条件的会员ID
        List<Long> memberIds = executeRules(segment.getRulesJson());

        // 清除旧结果
        resultMapper.deleteBySegment(segmentId);

        // 写入新结果
        LocalDateTime now = LocalDateTime.now();
        for (Long memberId : memberIds) {
            MemberSegmentResult result = new MemberSegmentResult();
            result.setSegmentId(segmentId);
            result.setMemberId(memberId);
            result.setJoinTime(now);
            resultMapper.insert(result);
        }

        // 更新分群人数和刷新时间
        segment.setEstimatedCount(memberIds.size());
        segment.setLastRefreshTime(now);
        segmentMapper.updateById(segment);

        log.info("分群刷新完成: segmentId={}, count={}", segmentId, memberIds.size());
        return memberIds.size();
    }

    @Override
    @Scheduled(cron = "0 30 3 * * ?") // 每天凌晨3:30（在打标任务之后）
    public void dailyRefreshAll() {
        List<MemberSegment> segments = segmentMapper.selectByRefreshMode("DAILY");
        log.info("开始每日分群刷新，分群数: {}", segments.size());
        for (MemberSegment segment : segments) {
            try {
                refreshSegment(segment.getId());
            } catch (Exception e) {
                log.error("分群刷新失败: segmentId={}", segment.getId(), e);
            }
        }
    }

    @Override
    public int estimateCount(String rulesJson) {
        return executeRules(rulesJson).size();
    }

    @Override
    public List<Long> getMemberIds(Long segmentId) {
        return resultMapper.selectMemberIdsBySegment(segmentId);
    }

    @Override
    @Transactional
    public int sendCouponToSegment(Long segmentId, Long couponTemplateId, String operator) {
        List<Long> memberIds = getMemberIds(segmentId);
        if (memberIds.isEmpty()) {
            // 先刷新一次
            refreshSegment(segmentId);
            memberIds = getMemberIds(segmentId);
        }

        int successCount = 0;
        for (Long memberId : memberIds) {
            try {
                userCouponService.receive(memberId, couponTemplateId);
                successCount++;
            } catch (Exception e) {
                log.warn("发券失败: memberId={}, couponId={}, reason={}", memberId, couponTemplateId, e.getMessage());
            }
        }
        log.info("定向发券完成: segmentId={}, couponId={}, total={}, success={}", segmentId, couponTemplateId, memberIds.size(), successCount);
        return successCount;
    }

    @Override
    public Map<String, Object> getSegmentStats(Long segmentId) {
        MemberSegment segment = segmentMapper.selectById(segmentId);
        Map<String, Object> stats = new HashMap<>();
        if (segment == null) return stats;
        stats.put("segmentName", segment.getSegmentName());
        stats.put("estimatedCount", segment.getEstimatedCount());
        stats.put("lastRefreshTime", segment.getLastRefreshTime());
        stats.put("refreshMode", segment.getRefreshMode());
        stats.put("actualCount", resultMapper.countBySegment(segmentId));
        return stats;
    }

    /**
     * 分群规则引擎核心：解析 rulesJson 执行规则，返回符合条件的会员ID集合
     *
     * 规则格式：
     * {
     *   "logic": "AND",  // AND / OR
     *   "conditions": [
     *     {"field": "rfm_level",         "operator": "in",    "value": ["VIP","GROWTH"]},
     *     {"field": "lifecycle",         "operator": "eq",    "value": "MATURE"},
     *     {"field": "tags",              "operator": "contains", "value": "GURBAN_HIGH_INTENT"},
     *     {"field": "last_order_days",   "operator": "lte",   "value": 180},
     *     {"field": "member_level",      "operator": "gte",   "value": 2}
     *   ]
     * }
     */
    private List<Long> executeRules(String rulesJson) {
        if (rulesJson == null || rulesJson.trim().isEmpty()) {
            return Collections.emptyList();
        }

        JSONObject rules = JSON.parseObject(rulesJson);
        String logic = rules.getString("logic");
        JSONArray conditions = rules.getJSONArray("conditions");

        if (conditions == null || conditions.isEmpty()) {
            return Collections.emptyList();
        }

        // 获取全量会员ID
        List<Long> allMemberIds = memberMapper.selectList(
                new LambdaQueryWrapper<MallMember>()
                        .eq(MallMember::getStatus, 1)
                        .eq(MallMember::getIsDeleted, 0)
                        .select(MallMember::getId))
                .stream().map(MallMember::getId).collect(Collectors.toList());

        if (allMemberIds.isEmpty()) return Collections.emptyList();

        // 逐条件过滤
        Set<Long> resultSet = "AND".equals(logic) ?
                new HashSet<>(allMemberIds) : new HashSet<>();

        for (int i = 0; i < conditions.size(); i++) {
            JSONObject cond = conditions.getJSONObject(i);
            String field = cond.getString("field");
            String operator = cond.getString("operator");
            Object value = cond.get("value");

            Set<Long> conditionResult = evaluateCondition(field, operator, value, allMemberIds);

            if ("AND".equals(logic)) {
                resultSet.retainAll(conditionResult);
            } else {
                resultSet.addAll(conditionResult);
            }
        }

        return new ArrayList<>(resultSet);
    }

    /**
     * 单条件评估：返回满足条件的会员ID集合
     */
    private Set<Long> evaluateCondition(String field, String operator, Object value, List<Long> allMemberIds) {
        Set<Long> result = new HashSet<>();

        switch (field) {
            case "rfm_level":
            case "lifecycle":
            case "consumption_level":
                // 标签类条件：从 member_tag_relation 中查
                String tagCode = fieldToTagCode(field);
                List<String> allowedValues = getStringList(value);
                List<MemberTagRelation> relations = tagRelationMapper.selectList(
                        new LambdaQueryWrapper<MemberTagRelation>()
                                .eq(MemberTagRelation::getTagCode, tagCode)
                                .in(MemberTagRelation::getTagValue, allowedValues));
                relations.forEach(r -> result.add(r.getMemberId()));
                break;

            case "tags":
                // 会员是否有指定标签（contains）
                String tagCodeVal = value.toString();
                result.addAll(tagRelationMapper.selectMemberIdsByTag(tagCodeVal));
                break;

            case "member_level":
                // 会员等级
                int levelValue = Integer.parseInt(value.toString());
                List<MallMember> levelMembers = memberMapper.selectList(
                        new LambdaQueryWrapper<MallMember>()
                                .eq(MallMember::getStatus, 1)
                                .eq(MallMember::getIsDeleted, 0));
                for (MallMember m : levelMembers) {
                    if (m.getMemberLevel() != null) {
                        boolean match = compareInt(m.getMemberLevel(), operator, levelValue);
                        if (match) result.add(m.getId());
                    }
                }
                break;

            case "last_order_days":
                // 最后下单距今天数：lte/gte
                // 简化：通过会员的lastLoginTime近似（实际应从订单表查）
                int days = Integer.parseInt(value.toString());
                LocalDateTime threshold = LocalDateTime.now().minusDays(days);
                List<MallMember> members = memberMapper.selectList(
                        new LambdaQueryWrapper<MallMember>()
                                .eq(MallMember::getStatus, 1)
                                .eq(MallMember::getIsDeleted, 0));
                for (MallMember m : members) {
                    if (m.getLastLoginTime() != null) {
                        boolean match = "lte".equals(operator) ?
                                m.getLastLoginTime().isAfter(threshold) :
                                m.getLastLoginTime().isBefore(threshold);
                        if (match) result.add(m.getId());
                    }
                }
                break;

            default:
                // 未知字段，返回空集（AND逻辑会清空结果）
                log.warn("未知分群条件字段: {}", field);
                break;
        }
        return result;
    }

    private String fieldToTagCode(String field) {
        switch (field) {
            case "rfm_level": return "RFM_LEVEL";
            case "lifecycle": return "LIFECYCLE";
            case "consumption_level": return "CONSUMPTION_LEVEL";
            default: return field.toUpperCase();
        }
    }

    private List<String> getStringList(Object value) {
        if (value instanceof JSONArray) {
            return ((JSONArray) value).toJavaList(String.class);
        }
        return Collections.singletonList(value.toString());
    }

    private boolean compareInt(int actual, String operator, int expected) {
        switch (operator) {
            case "eq": return actual == expected;
            case "gte": return actual >= expected;
            case "lte": return actual <= expected;
            case "gt": return actual > expected;
            case "lt": return actual < expected;
            default: return false;
        }
    }
}
