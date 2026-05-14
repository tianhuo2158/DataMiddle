package com.platform.module.scheduler.controller;

import com.platform.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * 事件总线监控接口 - 数据调度层
 * 
 * @author platform
 * @since 2026-01-11
 */
@Slf4j
@RestController
@RequestMapping("/scheduler/event-monitor")
@RequiredArgsConstructor
@Tag(name = "数据调度-事件监控", description = "事件总线监控接口")
public class EventMonitorController {
    
    @Autowired(required = false)
    private RabbitAdmin rabbitAdmin;
    
    /**
     * 获取队列状态信息
     */
    @Operation(summary = "获取队列状态", description = "获取所有队列的状态信息")
    @GetMapping("/queue-status")
    public Result<Map<String, Object>> getQueueStatus() {
        log.info("查询队列状态");
        
        if (rabbitAdmin == null) {
            return Result.fail("RabbitMQ未配置");
        }
        
        try {
            Map<String, Object> status = new HashMap<>();
            
            // 获取各个队列的信息
            String[] queues = {
                "queue.inventory.change",
                "queue.inventory.sync",
                "queue.order.status",
                "queue.order.callback",
                "queue.member.push",
                "queue.dlx"
            };
            
            for (String queueName : queues) {
                Properties props = rabbitAdmin.getQueueProperties(queueName);
                if (props != null) {
                    Map<String, Object> queueInfo = new HashMap<>();
                    queueInfo.put("messageCount", props.get("QUEUE_MESSAGE_COUNT"));
                    queueInfo.put("consumerCount", props.get("QUEUE_CONSUMER_COUNT"));
                    status.put(queueName, queueInfo);
                }
            }
            
            return Result.success(status);
        } catch (Exception e) {
            log.error("获取队列状态失败", e);
            return Result.fail("获取队列状态失败: " + e.getMessage());
        }
    }
    
    /**
     * 清空队列（仅用于测试环境）
     */
    @Operation(summary = "清空队列", description = "清空指定队列的所有消息（仅用于测试）")
    @DeleteMapping("/queue/{queueName}")
    public Result<Void> purgeQueue(@PathVariable String queueName) {
        log.warn("清空队列: {}", queueName);
        
        if (rabbitAdmin == null) {
            return Result.fail("RabbitMQ未配置");
        }
        
        try {
            rabbitAdmin.purgeQueue(queueName);
            return Result.success();
        } catch (Exception e) {
            log.error("清空队列失败: {}", queueName, e);
            return Result.fail("清空队列失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取死信队列消息（用于排查问题）
     */
    @Operation(summary = "获取死信队列状态", description = "获取死信队列的消息数量")
    @GetMapping("/dlx-status")
    public Result<Map<String, Object>> getDlxStatus() {
        log.info("查询死信队列状态");
        
        if (rabbitAdmin == null) {
            return Result.fail("RabbitMQ未配置");
        }
        
        try {
            Properties props = rabbitAdmin.getQueueProperties("queue.dlx");
            if (props != null) {
                Map<String, Object> status = new HashMap<>();
                status.put("messageCount", props.get("QUEUE_MESSAGE_COUNT"));
                status.put("consumerCount", props.get("QUEUE_CONSUMER_COUNT"));
                return Result.success(status);
            }
            return Result.fail("死信队列不存在");
        } catch (Exception e) {
            log.error("获取死信队列状态失败", e);
            return Result.fail("获取死信队列状态失败: " + e.getMessage());
        }
    }
}
