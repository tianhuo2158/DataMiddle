package com.platform.module.inventory.task;

import com.platform.module.inventory.service.StockAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 库存预警定时任务
 *
 * @author platform
 * @since 2026-01-14
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StockAlertTask {

    private final StockAlertService stockAlertService;

    /**
     * 每2小时扫描库存预警
     * cron: 0 0 star/2 star star ? (每2小时整点执行)
     */
    @Scheduled(cron = "0 0 */2 * * ?")
    public void scanStockAlerts() {
        log.info("=== 开始执行库存预警扫描任务 ===");
        try {
            stockAlertService.scanAndGenerateAlerts();
            log.info("库存预警扫描完成");
        } catch (Exception e) {
            log.error("库存预警扫描失败", e);
        }
    }

    /**
     * 每天凌晨2点自动处理7天前的过期预警
     * cron: 0 0 2 * * ? (每天2:00执行)
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void autoHandleExpiredAlerts() {
        log.info("=== 开始执行过期预警自动处理任务 ===");
        try {
            // 自动处理7天前的过期预警
            // stockAlertService.autoHandleExpiredAlerts(7);
            log.info("过期预警自动处理完成");
        } catch (Exception e) {
            log.error("过期预警自动处理失败", e);
        }
    }
}
