package com.platform.module.scheduler.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.common.result.Result;
import com.platform.module.scheduler.entity.EventLog;
import com.platform.module.scheduler.service.EventLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 事件日志查询接口 - 数据调度层
 * 
 * @author platform
 * @since 2026-01-11
 */
@Slf4j
@RestController
@RequestMapping("/scheduler/event-log")
@RequiredArgsConstructor
@Tag(name = "数据调度-事件日志", description = "事件日志查询接口（事件审计与追溯）")
public class EventLogController {
    
    private final EventLogService eventLogService;
    
    /**
     * 分页查询事件日志
     */
    @Operation(summary = "分页查询事件日志", description = "支持按事件类型、业务单号、时间范围查询")
    @GetMapping("/page")
    public Result<Page<EventLog>> page(
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String businessNo,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize
    ) {
        log.info("查询事件日志: eventType={}, businessNo={}, startTime={}, endTime={}", 
                eventType, businessNo, startTime, endTime);
        
        Page<EventLog> page = eventLogService.queryEventLogs(
                eventType, businessNo, startTime, endTime, pageNum, pageSize
        );
        
        return Result.success(page);
    }
    
    /**
     * 根据事件ID查询
     */
    @Operation(summary = "根据事件ID查询", description = "根据事件ID查询单条事件日志")
    @GetMapping("/{eventId}")
    public Result<EventLog> getByEventId(@PathVariable String eventId) {
        log.info("根据事件ID查询: eventId={}", eventId);
        
        EventLog eventLog = eventLogService.getByEventId(eventId);
        if (eventLog == null) {
            return Result.fail("事件日志不存在");
        }
        
        return Result.success(eventLog);
    }
    
    /**
     * 查询失败的事件（用于排查问题）
     */
    @Operation(summary = "查询失败的事件", description = "查询处理失败的事件日志")
    @GetMapping("/failed")
    public Result<?> queryFailedEvents(@RequestParam(defaultValue = "100") int limit) {
        log.info("查询失败的事件: limit={}", limit);
        
        return Result.success(eventLogService.queryFailedEvents(limit));
    }
}
