package com.platform.module.mall.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.mall.entity.PushRecord;
import com.platform.module.mall.entity.PushTask;

import java.util.Map;

public interface IPushTaskService {

    /**
     * 创建推送任务（草稿）
     */
    PushTask createTask(PushTask task);

    /**
     * 更新任务基本信息（仅 DRAFT 状态可改）
     */
    void updateTask(PushTask task);

    /**
     * 取消任务
     */
    void cancelTask(Long id);

    /**
     * 执行任务（立即发送）
     */
    Map<String, Object> executeTask(Long id);

    /**
     * 分页查询任务列表
     */
    Page<PushTask> pageTask(Long current, Long size, String taskName, String taskType, String status);

    /**
     * 查询任务详情
     */
    PushTask getTaskById(Long id);

    /**
     * 分页查询推送明细
     */
    Page<PushRecord> pageRecord(Long current, Long size, Long taskId, Long memberId, String status);

    /**
     * 任务执行统计（全量概览）
     */
    Map<String, Object> statistics();
}
