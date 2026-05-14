package com.platform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 平台系统启动类
 * 
 * @author platform
 * @since 2026-01-02
 */
@SpringBootApplication
@EnableScheduling
@MapperScan({"com.platform.module.*.mapper", "com.platform.module.*.*.*.mapper"})
public class PlatformSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlatformSystemApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("  平台系统启动成功!");
        System.out.println("  API文档地址: http://localhost:8080/api/doc.html");
        System.out.println("  Druid监控: http://localhost:8080/api/druid");
        System.out.println("========================================\n");
    }
}
