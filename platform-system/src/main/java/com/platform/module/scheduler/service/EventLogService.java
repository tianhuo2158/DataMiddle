package com.platform.module.scheduler.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.platform.module.event.dto.InventoryChangeEvent;
import com.platform.module.event.dto.MemberDataEvent;
import com.platform.module.event.dto.OrderStatusEvent;
import com.platform.module.scheduler.entity.EventLog;
import com.platform.module.scheduler.mapper.EventLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 事件日志服务
 * 
 * @author platform
 * @since 2026-01-11
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EventLogService {
    
    private final EventLogMapper eventLogMapper;
    
    /**
     * 记录库存变动事件
     */
    public void logInventoryEvent(InventoryChangeEvent event, String processStatus, String errorMessage) {
        try {
            EventLog eventLog = EventLog.builder()
                    .eventId(event.getEventId())
                    .eventType("INVENTORY")
                    .eventSubtype(event.getEventType())  // INBOUND, OUTBOUND, TRANSFER, CHECK
                    .businessType(event.getBillType())
                    .businessNo(event.getBillNo())
                    .eventSource("SYSTEM")
                    .eventData(JSON.toJSONString(event))
                    .eventTime(event.getEventTime())
                    .processStatus(processStatus)
                    .retryCount(0)
                    .errorMessage(errorMessage)
                    .build();
            
            eventLogMapper.insert(eventLog);
            log.debug("记录库存事件日志成功: eventId={}", event.getEventId());
        } catch (Exception e) {
            log.error("记录库存事件日志失败: {}", event, e);
        }
    }
    
    /**
     * 记录订单状态事件
     */
    public void logOrderEvent(OrderStatusEvent event, String processStatus, String errorMessage) {
        try {
            EventLog eventLog = EventLog.builder()
                    .eventId(event.getEventId())
                    .eventType("ORDER")
                    .eventSubtype("STATUS")
                    .businessType(event.getOrderType())
                    .businessNo(event.getOrderNo())
                    .eventSource(event.getCallbackType() != null ? event.getCallbackType() : "SYSTEM")
                    .eventData(JSON.toJSONString(event))
                    .eventTime(event.getEventTime())
                    .processStatus(processStatus)
                    .retryCount(0)
                    .errorMessage(errorMessage)
                    .build();
            
            eventLogMapper.insert(eventLog);
            log.debug("记录订单事件日志成功: eventId={}", event.getEventId());
        } catch (Exception e) {
            log.error("记录订单事件日志失败: {}", event, e);
        }
    }
    
    /**
     * 记录会员数据事件
     */
    public void logMemberEvent(MemberDataEvent event, String processStatus, String errorMessage) {
        try {
            EventLog eventLog = EventLog.builder()
                    .eventId(event.getEventId())
                    .eventType("MEMBER")
                    .eventSubtype(event.getEventType())  // INFO, ORDER, POINTS, LEVEL
                    .businessType("MEMBER")
                    .businessNo(event.getCustomerCode())
                    .eventSource("SYSTEM")
                    .eventData(JSON.toJSONString(event))
                    .eventTime(event.getEventTime())
                    .processStatus(processStatus)
                    .retryCount(0)
                    .errorMessage(errorMessage)
                    .build();
            
            eventLogMapper.insert(eventLog);
            log.debug("记录会员事件日志成功: eventId={}", event.getEventId());
        } catch (Exception e) {
            log.error("记录会员事件日志失败: {}", event, e);
        }
    }
    
    /**
     * 查询事件日志（分页）
     */
    public Page<EventLog> queryEventLogs(String eventType, String businessNo, 
                                          LocalDateTime startTime, LocalDateTime endTime,
                                          int pageNum, int pageSize) {
        LambdaQueryWrapper<EventLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(eventType != null, EventLog::getEventType, eventType)
                .like(businessNo != null, EventLog::getBusinessNo, businessNo)
                .ge(startTime != null, EventLog::getEventTime, startTime)
                .le(endTime != null, EventLog::getEventTime, endTime)
                .orderByDesc(EventLog::getCreateTime);
        
        return eventLogMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }
    
    /**
     * 根据事件ID查询
     */
    public EventLog getByEventId(String eventId) {
        return eventLogMapper.selectOne(
                new LambdaQueryWrapper<EventLog>()
                        .eq(EventLog::getEventId, eventId)
        );
    }
    
    /**
     * 查询失败的事件（用于重试）
     */
    public List<EventLog> queryFailedEvents(int limit) {
        return eventLogMapper.selectList(
                new LambdaQueryWrapper<EventLog>()
                        .eq(EventLog::getProcessStatus, "FAILED")
                        .lt(EventLog::getRetryCount, 3)
                        .orderByAsc(EventLog::getCreateTime)
                        .last("LIMIT " + limit)
        );
    }
    
    /**
     * 更新重试状态
     */
    public void updateRetryStatus(Long id, String processStatus, int retryCount, String errorMessage) {
        EventLog eventLog = new EventLog();
        eventLog.setId(id);
        eventLog.setProcessStatus(processStatus);
        eventLog.setRetryCount(retryCount);
        eventLog.setErrorMessage(errorMessage);
        eventLogMapper.updateById(eventLog);
    }
}
