package com.platform.module.mall.util;

import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 订单号生成器
 * 规则: MALL + yyyyMMddHHmmss + 6位序列号
 * 示例: MALL20260118143025000001
 */
@Component
public class OrderNoGenerator {
    
    private static final String PREFIX = "MALL";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final AtomicInteger SEQUENCE = new AtomicInteger(1);
    private static final int MAX_SEQUENCE = 999999;
    
    /**
     * 生成订单号
     */
    public String generate() {
        // 日期时间部分
        String dateTime = LocalDateTime.now().format(DATE_FORMAT);
        
        // 序列号部分（6位，不足补0）
        int seq = SEQUENCE.getAndIncrement();
        if (seq > MAX_SEQUENCE) {
            SEQUENCE.set(1);
            seq = 1;
        }
        String sequence = String.format("%06d", seq);
        
        // 拼接订单号
        return PREFIX + dateTime + sequence;
    }
}
