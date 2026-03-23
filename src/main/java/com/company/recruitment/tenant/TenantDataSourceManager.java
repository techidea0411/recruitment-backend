package com.company.recruitment.tenant;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages one HikariCP connection pool per tenant.
 * Pools are created lazily on first access and cached for reuse.
 */
@Slf4j
@Component
public class TenantDataSourceManager {

    @Value("${spring.datasource.url}")
    private String masterUrl;

    @Value("${spring.datasource.username}")
    private String masterUsername;

    @Value("${spring.datasource.password}")
    private String masterPassword;

    private final Map<String, HikariDataSource> pools = new ConcurrentHashMap<>();

    /**
     * Returns (or creates) the HikariCP pool for the given tenant slug.
     */
    public DataSource getDataSource(String tenantId) {
        return pools.computeIfAbsent(tenantId, this::createPool);
    }

    /**
     * Provisions a new tenant: creates HikariCP pool + runs Flyway V1 migration
     * on the tenant schema. Idempotent — safe to call multiple times.
     */
    public void provision(String tenantId) {
        String schema = schemaName(tenantId);
        DataSource ds = getDataSource(tenantId);
        log.info("Running Flyway migrations for tenant='{}' schema='{}'", tenantId, schema);

        Flyway flyway = Flyway.configure()
                .dataSource(ds)
                .schemas(schema)
                .createSchemas(true)
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .load();
        flyway.migrate();

        log.info("Provisioning complete for tenant='{}'", tenantId);
    }

    public void close(String tenantId) {
        HikariDataSource ds = pools.remove(tenantId);
        if (ds != null && !ds.isClosed()) {
            ds.close();
            log.info("Closed pool for tenant='{}'", tenantId);
        }
    }

    public boolean exists(String tenantId) {
        return pools.containsKey(tenantId);
    }

    // ── private ──────────────────────────────────────────────────────────────

    private HikariDataSource createPool(String tenantId) {
        String schema = schemaName(tenantId);
        // Replace currentSchema value in the JDBC URL
        String url = masterUrl.contains("currentSchema=")
                ? masterUrl.replaceAll("currentSchema=[^&?]*", "currentSchema=" + schema)
                : masterUrl + (masterUrl.contains("?") ? "&" : "?") + "currentSchema=" + schema;

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(url);
        cfg.setUsername(masterUsername);
        cfg.setPassword(masterPassword);
        cfg.setDriverClassName("org.postgresql.Driver");
        cfg.setMaximumPoolSize(10);
        cfg.setMinimumIdle(2);
        cfg.setIdleTimeout(300_000);
        cfg.setConnectionTimeout(20_000);
        cfg.setPoolName("HikariPool-" + tenantId);

        log.info("Created connection pool for tenant='{}' schema='{}'", tenantId, schema);
        return new HikariDataSource(cfg);
    }

    public static String schemaName(String tenantId) {
        return "tenant_" + tenantId;
    }
}
