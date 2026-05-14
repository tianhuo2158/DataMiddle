package com.platform.module.presale.service;

import com.platform.module.presale.service.VirtualQuotaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 配额实时监控大屏推送服务
 * <p>
 * 通过 STOMP WebSocket 定时广播虚拟仓配额监控数据到订阅客户端
 * 订阅主题: /topic/quota-dashboard
 *
 * @author platform
 * @since 2026-04-30
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuotaDashboardPushService {

    private final SimpMessagingTemplate messagingTemplate;
    private final VirtualQuotaService virtualQuotaService;

    private static final String TOPIC = "/topic/quota-dashboard";
    private static final String ALERT_TOPIC = "/topic/quota-alert";

    /**
     * 每5秒推送一次配额监控大盘数据
     */
    @Scheduled(fixedRate = 5000)
    public void pushDashboard() {
        try {
            Map<String, Object> dashboard = virtualQuotaService.getOversellMonitorDashboard();
            dashboard.put("pushTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            dashboard.put("type", "DASHBOARD");
            messagingTemplate.convertAndSend(TOPIC, dashboard);
        } catch (Exception e) {
            log.debug("[QuotaDashboard] push dashboard error: {}", e.getMessage());
        }
    }

    /**
     * 每10秒检测预警配额并推送（剩余低于10%）
     */
    @Scheduled(fixedRate = 10000)
    public void pushAlerts() {
        try {
            List<Map<String, Object>> alerts = virtualQuotaService.getAlertQuotas(10);
            if (!alerts.isEmpty()) {
                Map<String, Object> payload = new HashMap<>();
                payload.put("type", "ALERT");
                payload.put("alertCount", alerts.size());
                payload.put("alerts", alerts);
                payload.put("pushTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                messagingTemplate.convertAndSend(ALERT_TOPIC, payload);
                log.info("[QuotaDashboard] pushed {} quota alerts", alerts.size());
            }
        } catch (Exception e) {
            log.debug("[QuotaDashboard] push alerts error: {}", e.getMessage());
        }
    }

    /**
     * 手动触发推送一次大盘数据（供 REST 接口调用）
     */
    public void pushNow() {
        try {
            Map<String, Object> dashboard = virtualQuotaService.getOversellMonitorDashboard();
            dashboard.put("pushTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            dashboard.put("type", "MANUAL");
            messagingTemplate.convertAndSend(TOPIC, dashboard);
            log.info("[QuotaDashboard] manual push triggered");
        } catch (Exception e) {
            log.error("[QuotaDashboard] manual push error", e);
        }
    }
}
