package com.platform.module.integration.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.module.integration.entity.SyncLog;
import com.platform.module.integration.entity.SyncTask;
import com.platform.module.integration.enums.SyncStatus;
import com.platform.module.integration.mapper.SyncLogMapper;
import com.platform.module.integration.mapper.SyncTaskMapper;
import com.platform.module.integration.service.SyncTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 同步任务Service实现
 */
@Service
@RequiredArgsConstructor
public class SyncTaskServiceImpl extends ServiceImpl<SyncTaskMapper, SyncTask> implements SyncTaskService {

    private final SyncLogMapper syncLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SyncTask createTask(Integer taskType, String targetSystem, String dataType,
                               Long businessId, String businessCode, String requestData) {
        SyncTask task = new SyncTask();
        task.setTaskNo("SYNC" + DateUtil.format(LocalDateTime.now(), "yyyyMMddHHmmssSSS"));
        task.setTaskType(taskType);
        task.setSyncDirection(1); // 默认中台→外部
        task.setTargetSystem(targetSystem);
        task.setDataType(dataType);
        task.setBusinessId(businessId);
        task.setBusinessCode(businessCode);
        task.setStatus(SyncStatus.PENDING.getCode());
        task.setRequestData(requestData);
        task.setRetryCount(0);
        task.setMaxRetryCount(3);
        
        save(task);
        return task;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startSync(Long taskId) {
        SyncTask task = getById(taskId);
        if (task != null) {
            task.setStatus(SyncStatus.SYNCING.getCode());
            task.setStartTime(LocalDateTime.now());
            updateById(task);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncSuccess(Long taskId, String responseData, Long duration) {
        SyncTask task = getById(taskId);
        if (task != null) {
            task.setStatus(SyncStatus.SUCCESS.getCode());
            task.setResponseData(responseData);
            task.setCompleteTime(LocalDateTime.now());
            task.setDuration(duration);
            updateById(task);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncFailed(Long taskId, String errorMessage, Long duration) {
        SyncTask task = getById(taskId);
        if (task != null) {
            task.setStatus(SyncStatus.FAILED.getCode());
            task.setErrorMessage(errorMessage);
            task.setCompleteTime(LocalDateTime.now());
            task.setDuration(duration);
            task.setRetryCount(task.getRetryCount() + 1);
            
            // 如果未超过最大重试次数,设置下次重试时间(5分钟后)
            if (task.getRetryCount() < task.getMaxRetryCount()) {
                task.setNextRetryTime(LocalDateTime.now().plusMinutes(5));
            }
            
            updateById(task);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addLog(Long taskId, String taskNo, Integer logLevel, String logContent, String stackTrace) {
        SyncLog log = new SyncLog();
        log.setTaskId(taskId);
        log.setTaskNo(taskNo);
        log.setLogLevel(logLevel);
        log.setLogContent(logContent);
        log.setStackTrace(stackTrace);
        syncLogMapper.insert(log);
    }
}
