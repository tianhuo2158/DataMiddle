package com.platform.module.inventory.task;

import com.platform.module.inventory.service.StockLockService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 库存锁定定时任务
 */
@Slf4j
@Component
public class StockLockTask {
    
    @Autowired
    private StockLockService stockLockService;
    
    /**
     * 每小时自动释放过期锁定
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void autoUnlockExpired() {
        log.info("开始自动释放过期库存锁定...");
        try {
            int count = stockLockService.autoUnlockExpired();
            log.info("自动释放过期锁定完成: {}条", count);
        } catch (Exception e) {
            log.error("自动释放过期锁定失败", e);
        }
    }
}
