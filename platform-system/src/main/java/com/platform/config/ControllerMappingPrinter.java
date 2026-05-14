package com.platform.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Map;

/**
 * 启动时打印所有Controller映射 - 临时诊断配置
 *
 * @author platform
 * @since 2026-01-22
 */
@Slf4j
@Configuration
public class ControllerMappingPrinter {

    @Bean
    public CommandLineRunner printControllerMappings(ApplicationContext context) {
        return args -> {
            log.info("========================================");
            log.info("开始检查Controller映射");
            log.info("========================================");

            RequestMappingHandlerMapping handlerMapping = context.getBean(RequestMappingHandlerMapping.class);
            Map<RequestMappingInfo, HandlerMethod> mappings = handlerMapping.getHandlerMethods();

            if (mappings.isEmpty()) {
                log.error("❌ 没有找到任何Controller映射!");
            } else {
                log.info("✓ 找到 {} 个Controller映射:", mappings.size());
                
                // 只打印picking相关的映射
                mappings.forEach((info, method) -> {
                    String path = info.toString();
                    if (path.contains("picking") || path.contains("sales")) {
                        log.info("  → {}", info);
                    }
                });
            }

            log.info("========================================");
        };
    }
}
