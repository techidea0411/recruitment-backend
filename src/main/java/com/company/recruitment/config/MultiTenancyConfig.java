package com.company.recruitment.config;

import com.company.recruitment.tenant.TenantDataSourceManager;
import com.company.recruitment.tenant.TenantRoutingDataSource;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

/**
 * Replaces Spring Boot's DataSource + Flyway auto-configuration with a
 * multi-tenant-aware setup:
 *
 *  masterDataSource     → fixed HikariCP pool pointing to the master schema
 *  dataSource (@Primary) → TenantRoutingDataSource that delegates per-request
 *
 * Flyway runs only on the master schema at startup; tenant schemas are
 * provisioned on demand via TenantDataSourceManager.provision().
 */
@Slf4j
@Configuration
public class MultiTenancyConfig {

    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${spring.datasource.hikari.maximum-pool-size:20}")
    private int maxPoolSize;

    @Value("${spring.datasource.hikari.minimum-idle:5}")
    private int minIdle;

    @Value("${spring.datasource.hikari.idle-timeout:300000}")
    private long idleTimeout;

    @Value("${spring.datasource.hikari.connection-timeout:20000}")
    private long connectionTimeout;

    // ── Master datasource (always points to 'recruitment' schema) ─────────────

    @Bean("masterDataSource")
    public HikariDataSource masterDataSource() {
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(url);
        cfg.setUsername(username);
        cfg.setPassword(password);
        cfg.setDriverClassName("org.postgresql.Driver");
        cfg.setMaximumPoolSize(maxPoolSize);
        cfg.setMinimumIdle(minIdle);
        cfg.setIdleTimeout(idleTimeout);
        cfg.setConnectionTimeout(connectionTimeout);
        cfg.setPoolName("HikariPool-master");
        log.info("Master datasource created → {}", url);
        return new HikariDataSource(cfg);
    }

    // ── Routing datasource — @Primary so JPA & Spring use it by default ───────

    @Bean
    @Primary
    public DataSource dataSource(@Qualifier("masterDataSource") HikariDataSource masterDataSource,
                                 TenantDataSourceManager tenantDataSourceManager) {
        return new TenantRoutingDataSource(tenantDataSourceManager, masterDataSource);
    }

    // ── Flyway — runs ONLY on master schema at startup ────────────────────────

    @Bean(initMethod = "migrate")
    public Flyway flyway(@Qualifier("masterDataSource") DataSource masterDataSource) {
        return Flyway.configure()
                .dataSource(masterDataSource)
                .schemas("recruitment")
                .locations("classpath:db/migration", "classpath:db/master")
                .baselineOnMigrate(true)
                .load();
    }
}
