package com.platform.module.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.*;
import com.platform.module.mall.mapper.*;
import com.platform.module.mall.service.IPushTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * C4 定向推送任务 ServiceImpl
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PushTaskServiceImpl implements IPushTaskService {

    private final PushTaskMapper pushTaskMapper;
    private final PushRecordMapper pushRecordMapper;
    private final MemberSegmentResultMapper segmentResultMapper;
    private final MallMemberMapper memberMapper;
    private final MallMemberCouponReceiveMapper receiveMapper;

    // -------------------------------------------------------
    // Task CRUD
    // -------------------------------------------------------

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PushTask createTask(PushTask task) {
        // Generate task no
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long seq = pushTaskMapper.selectCount(null) + 1;
        task.setTaskNo(String.format("PT-%s-%03d", date, seq));
        task.setStatus("DRAFT");
        task.setSentCount(0);
        task.setSuccessCount(0);
        task.setFailCount(0);
        if (task.getPointsAmount() == null) task.setPointsAmount(0);

        // Pre-calculate target count
        if (task.getSegmentId() != null) {
            Long cnt = segmentResultMapper.countBySegment(task.getSegmentId());
            task.setTargetCount(cnt != null ? cnt.intValue() : 0);
        }

        pushTaskMapper.insert(task);
        return task;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTask(PushTask task) {
        PushTask existing = pushTaskMapper.selectById(task.getId());
        if (existing == null) throw new RuntimeException("Task not found: " + task.getId());
        if (!"DRAFT".equals(existing.getStatus())) {
            throw new RuntimeException("Only DRAFT tasks can be updated");
        }
        pushTaskMapper.updateById(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTask(Long id) {
        PushTask task = pushTaskMapper.selectById(id);
        if (task == null) throw new RuntimeException("Task not found: " + id);
        if ("DONE".equals(task.getStatus()) || "RUNNING".equals(task.getStatus())) {
            throw new RuntimeException("Cannot cancel DONE or RUNNING task");
        }
        task.setStatus("CANCELLED");
        pushTaskMapper.updateById(task);
    }

    // -------------------------------------------------------
    // Execute
    // -------------------------------------------------------

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> executeTask(Long id) {
        PushTask task = pushTaskMapper.selectById(id);
        if (task == null) throw new RuntimeException("Task not found: " + id);
        if (!("DRAFT".equals(task.getStatus()) || "PENDING".equals(task.getStatus()))) {
            throw new RuntimeException("Task cannot be executed in status: " + task.getStatus());
        }

        // Mark as RUNNING
        task.setStatus("RUNNING");
        task.setStartTime(LocalDateTime.now());
        pushTaskMapper.updateById(task);

        // Get target member list
        List<Long> memberIds;
        if (task.getSegmentId() != null) {
            memberIds = segmentResultMapper.selectMemberIdsBySegment(task.getSegmentId());
        } else {
            // All active members
            LambdaQueryWrapper<MallMember> w = new LambdaQueryWrapper<>();
            w.select(MallMember::getId).eq(MallMember::getStatus, 1);
            memberIds = memberMapper.selectList(w)
                    .stream()
                    .map(MallMember::getId)
                    .collect(java.util.stream.Collectors.toList());
        }

        task.setTargetCount(memberIds.size());

        AtomicInteger successCnt = new AtomicInteger(0);
        AtomicInteger failCnt = new AtomicInteger(0);
        AtomicInteger skipCnt = new AtomicInteger(0);

        for (Long memberId : memberIds) {
            PushRecord record = new PushRecord();
            record.setTaskId(task.getId());
            record.setTaskNo(task.getTaskNo());
            record.setMemberId(memberId);
            record.setTaskType(task.getTaskType());
            record.setCouponId(task.getCouponId());
            record.setPointsAmount(task.getPointsAmount());

            // Fill member info
            MallMember member = memberMapper.selectById(memberId);
            if (member != null) {
                record.setMemberName(member.getNickname());
                record.setMemberPhone(member.getPhone());
            }

            try {
                if ("COUPON".equals(task.getTaskType())) {
                    doSendCoupon(task, record, memberId);
                } else {
                    // POINTS - just mark success (points system handled separately)
                    record.setStatus("SUCCESS");
                    record.setProcessTime(LocalDateTime.now());
                }

                if ("SUCCESS".equals(record.getStatus())) successCnt.incrementAndGet();
                else if ("SKIP".equals(record.getStatus())) skipCnt.incrementAndGet();
                else failCnt.incrementAndGet();

            } catch (Exception e) {
                log.warn("[PushTask] member={} failed: {}", memberId, e.getMessage());
                record.setStatus("FAIL");
                record.setFailReason(e.getMessage());
                record.setProcessTime(LocalDateTime.now());
                failCnt.incrementAndGet();
            }

            pushRecordMapper.insert(record);
        }

        // Update task stats
        task.setStatus("DONE");
        task.setSentCount(memberIds.size());
        task.setSuccessCount(successCnt.get());
        task.setFailCount(failCnt.get());
        task.setEndTime(LocalDateTime.now());
        pushTaskMapper.updateById(task);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("taskNo", task.getTaskNo());
        result.put("targetCount", memberIds.size());
        result.put("successCount", successCnt.get());
        result.put("skipCount", skipCnt.get());
        result.put("failCount", failCnt.get());
        return result;
    }

    /** 发券逻辑：创建 MallMemberCouponReceive 记录 */
    private void doSendCoupon(PushTask task, PushRecord record, Long memberId) {
        if (task.getCouponId() == null) {
            record.setStatus("FAIL");
            record.setFailReason("No coupon configured");
            record.setProcessTime(LocalDateTime.now());
            return;
        }
        // Check duplicate
        LambdaQueryWrapper<MallMemberCouponReceive> w = new LambdaQueryWrapper<>();
        w.eq(MallMemberCouponReceive::getMemberId, memberId)
         .eq(MallMemberCouponReceive::getCouponId, task.getCouponId());
        long existing = receiveMapper.selectCount(w);
        if (existing > 0) {
            record.setStatus("SKIP");
            record.setFailReason("Already received");
            record.setProcessTime(LocalDateTime.now());
            return;
        }

        String receiveCode = "RC-" + System.currentTimeMillis() + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        MallMemberCouponReceive receive = new MallMemberCouponReceive();
        receive.setGroupCode("JT001");
        receive.setMemberId(memberId);
        receive.setCouponId(task.getCouponId());
        receive.setCouponCode(task.getTaskNo());
        receive.setCouponName(task.getCouponName() != null ? task.getCouponName() : "Targeted Coupon");
        receive.setReceiveCode(receiveCode);
        receive.setReceiveSource("PUSH_TASK");
        receive.setReceiveDate(LocalDateTime.now());
        receive.setValidStartDate(LocalDateTime.now());
        receive.setValidEndDate(LocalDateTime.now().plusDays(30));
        receive.setStatus(1);

        receiveMapper.insert(receive);

        record.setReceiveCode(receiveCode);
        record.setStatus("SUCCESS");
        record.setProcessTime(LocalDateTime.now());
    }

    // -------------------------------------------------------
    // Query
    // -------------------------------------------------------

    @Override
    public Page<PushTask> pageTask(Long current, Long size, String taskName, String taskType, String status) {
        Page<PushTask> page = new Page<>(current, size);
        LambdaQueryWrapper<PushTask> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(taskName)) wrapper.like(PushTask::getTaskName, taskName);
        if (StringUtils.hasText(taskType)) wrapper.eq(PushTask::getTaskType, taskType);
        if (StringUtils.hasText(status)) wrapper.eq(PushTask::getStatus, status);
        wrapper.orderByDesc(PushTask::getCreateTime);
        return pushTaskMapper.selectPage(page, wrapper);
    }

    @Override
    public PushTask getTaskById(Long id) {
        return pushTaskMapper.selectById(id);
    }

    @Override
    public Page<PushRecord> pageRecord(Long current, Long size, Long taskId, Long memberId, String status) {
        Page<PushRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<PushRecord> wrapper = new LambdaQueryWrapper<>();
        if (taskId != null) wrapper.eq(PushRecord::getTaskId, taskId);
        if (memberId != null) wrapper.eq(PushRecord::getMemberId, memberId);
        if (StringUtils.hasText(status)) wrapper.eq(PushRecord::getStatus, status);
        wrapper.orderByDesc(PushRecord::getCreateTime);
        return pushRecordMapper.selectPage(page, wrapper);
    }

    @Override
    public Map<String, Object> statistics() {
        long totalTasks = pushTaskMapper.selectCount(null);

        LambdaQueryWrapper<PushTask> doneW = new LambdaQueryWrapper<>();
        doneW.eq(PushTask::getStatus, "DONE");
        long doneTasks = pushTaskMapper.selectCount(doneW);

        LambdaQueryWrapper<PushRecord> successW = new LambdaQueryWrapper<>();
        successW.eq(PushRecord::getStatus, "SUCCESS");
        long successRecords = pushRecordMapper.selectCount(successW);

        LambdaQueryWrapper<PushRecord> failW = new LambdaQueryWrapper<>();
        failW.eq(PushRecord::getStatus, "FAIL");
        long failRecords = pushRecordMapper.selectCount(failW);

        long totalRecords = pushRecordMapper.selectCount(null);
        double successRate = totalRecords > 0 ? (double) successRecords / totalRecords * 100 : 0;

        Map<String, Object> stat = new LinkedHashMap<>();
        stat.put("totalTasks", totalTasks);
        stat.put("doneTasks", doneTasks);
        stat.put("totalSent", totalRecords);
        stat.put("successCount", successRecords);
        stat.put("failCount", failRecords);
        stat.put("successRate", String.format("%.1f%%", successRate));
        return stat;
    }
}
