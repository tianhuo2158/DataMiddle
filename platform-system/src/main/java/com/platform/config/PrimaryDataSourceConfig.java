package com.platform.config;

import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * 主数据源配置（MySQL / Druid）
 *
 * 显式声明 @Primary，确保 JdbcTemplate / MyBatis-Plus 在多数据源环境下
 * 始终优先使用 MySQL 主数据源，而不会误用 Doris 数据源。
 */
@Configuration
public class PrimaryDataSourceConfig {

    /**
     * 主数据源：读取 spring.datasource.* 配置（Druid 连接池）
     * @Primary 保证 MyBatis-Plus 自动注入时选择此数据源
     */
    @Primary
    @Bean(name = "dataSource")
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource dataSource() {
        return new DruidDataSource();
    }

    /**
     * MySQL JdbcTemplate（@Primary 确保 Controller 使用此 JdbcTemplate）
     */
    @Primary
    @Bean(name = "jdbcTemplate")
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
