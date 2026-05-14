package com.platform.module.mall.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.mall.entity.PushRecord;
import com.platform.module.mall.entity.PushTask;
import com.platform.module.mall.service.IPushTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * C4 定向推送任务 Controller
 */
@Slf4j
@Tag(name = "C4 定向推送任务")
@RestController
@RequestMapping("/mall/push-task")
public class PushTaskController {

    @Autowired
    private IPushTaskService pushTaskService;

    @Operation(summary = "创建推送任务")
    @PostMapping("/create")
    public Result<PushTask> create(@RequestBody PushTask task) {
        PushTask created = pushTaskService.createTask(task);
        return Result.success("创建成功", created);
    }

    @Operation(summary = "更新推送任务（仅DRAFT状态）")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody PushTask task) {
        pushTaskService.updateTask(task);
        Result<Void> result = Result.success();
        result.setMessage("更新成功");
        return result;
    }

    @Operation(summary = "取消推送任务")
    @PutMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id) {
        pushTaskService.cancelTask(id);
        Result<Void> result = Result.success();
        result.setMessage("已取消");
        return result;
    }

    @Operation(summary = "立即执行推送任务")
    @PostMapping("/execute/{id}")
    public Result<Map<String, Object>> execute(@PathVariable Long id) {
        Map<String, Object> stat = pushTaskService.executeTask(id);
        return Result.success("执行完成", stat);
    }

    @Operation(summary = "分页查询任务列表")
    @GetMapping("/page")
    public Result<Page<PushTask>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String taskName,
            @RequestParam(required = false) String taskType,
            @RequestParam(required = false) String status) {
        Page<PushTask> page = pushTaskService.pageTask(current, size, taskName, taskType, status);
        return Result.success("查询成功", page);
    }

    @Operation(summary = "查询任务详情")
    @GetMapping("/get/{id}")
    public Result<PushTask> getById(@PathVariable Long id) {
        PushTask task = pushTaskService.getTaskById(id);
        return Result.success("查询成功", task);
    }

    @Operation(summary = "分页查询推送明细")
    @GetMapping("/record/page")
    public Result<Page<PushRecord>> recordPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long taskId,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) String status) {
        Page<PushRecord> page = pushTaskService.pageRecord(current, size, taskId, memberId, status);
        return Result.success("查询成功", page);
    }

    @Operation(summary = "推送任务全量统计")
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        Map<String, Object> stat = pushTaskService.statistics();
        return Result.success("查询成功", stat);
    }
}
