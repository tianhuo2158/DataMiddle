package com.platform.module.integration.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.module.integration.entity.SyncTask;

/**
 * 同步任务Service
 */
public interface SyncTaskService extends IService<SyncTask> {

    /**
     * 创建同步任务
     */
    SyncTask createTask(Integer taskType, String targetSystem, String dataType, 
                       Long businessId, String businessCode, String requestData);

    /**
     * 开始同步
     */
    void startSync(Long taskId);

    /**
     * 同步成功
     */
    void syncSuccess(Long taskId, String responseData, Long duration);

    /**
     * 同步失败
     */
    void syncFailed(Long taskId, String errorMessage, Long duration);

    /**
     * 记录日志
     */
    void addLog(Long taskId, String taskNo, Integer logLevel, String logContent, String stackTrace);
}
