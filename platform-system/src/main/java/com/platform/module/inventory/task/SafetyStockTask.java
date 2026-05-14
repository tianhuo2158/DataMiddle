package com.platform.module.inventory.task;

import com.platform.module.inventory.service.SafetyStockService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 安全库存定时任务
 */
@Slf4j
@Component
public class SafetyStockTask {
    
    @Autowired
    private SafetyStockService safetyStockService;
    
    /**
     * 每天早上8点检查安全库存
     */
    @Scheduled(cron = "0 0 8 * * ?")
    public void checkSafetyStock() {
        log.info("开始安全库存检查...");
        try {
            safetyStockService.checkAndAlert();
            log.info("安全库存检查完成");
        } catch (Exception e) {
            log.error("安全库存检查失败", e);
        }
    }
}
