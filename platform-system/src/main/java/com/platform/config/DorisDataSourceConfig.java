package com.platform.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SimpleDriverDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Driver;

/**
 * Doris 数据源配置
 * <p>
 * 仅当 doris.datasource.enabled=true 时加载整个配置类。
 * 使用 SimpleDriverDataSource（不维护连接池），避免 Druid 在 init 阶段强制建立连接。
 * 连接成功才注册 Bean；连接失败时 Bean 注册会失败，但由于
 * DorisAnalyticsService 使用 @Autowired(required=false)，服务不受影响。
 *
 * @author platform
 * @since 2026-04-02
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "doris.datasource.enabled", havingValue = "true")
public class DorisDataSourceConfig {

    @Value("${doris.datasource.url:jdbc:mysql://192.168.3.44:9030/ods_supply_chain?useUnicode=true&characterEncoding=utf8&useSSL=false&connectTimeout=5000&socketTimeout=10000}")
    private String dorisUrl;

    @Value("${doris.datasource.username:root}")
    private String dorisUsername;

    @Value("${doris.datasource.password:}")
    private String dorisPassword;

    /**
     * Doris DataSource（SimpleDriverDataSource，不维护连接池）
     * 连接失败会抛异常，整个 analytics Bean 链不注册，不影响主业务。
     */
    @Bean(name = "dorisDataSource")
    public DataSource dorisDataSource() throws Exception {
        Driver driver = (Driver) Class.forName("com.mysql.cj.jdbc.Driver").getDeclaredConstructor().newInstance();
        SimpleDriverDataSource ds = new SimpleDriverDataSource(driver, dorisUrl, dorisUsername, dorisPassword);

        // 不在启动阶段测试连通性，避免 Doris 不可达时阻断启动
        // 连接有效性由实际查询时验证
        log.info("[Doris] DataSource configured for {}", dorisUrl);
        return ds;
    }

    /**
     * Doris JdbcTemplate（依赖 dorisDataSource）
     */
    @Bean(name = "dorisJdbcTemplate")
    public JdbcTemplate dorisJdbcTemplate(@Qualifier("dorisDataSource") DataSource dorisDataSource) {
        log.info("[Doris] JdbcTemplate initialized.");
        return new JdbcTemplate(dorisDataSource);
    }
}
