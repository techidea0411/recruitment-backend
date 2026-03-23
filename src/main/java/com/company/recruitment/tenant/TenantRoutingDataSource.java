package com.company.recruitment.tenant;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

import javax.sql.DataSource;
import java.util.HashMap;

/**
 * Routes every JDBC connection to the correct tenant datasource.
 *
 * Resolution order:
 *  1. TenantContext has a tenant → use that tenant's HikariCP pool
 *  2. No tenant in context     → use the master datasource
 */
public class TenantRoutingDataSource extends AbstractRoutingDataSource {

    private final TenantDataSourceManager manager;
    private final DataSource masterDataSource;

    public TenantRoutingDataSource(TenantDataSourceManager manager, DataSource masterDataSource) {
        this.manager = manager;
        this.masterDataSource = masterDataSource;

        // AbstractRoutingDataSource requires at least an empty map + a default
        setTargetDataSources(new HashMap<>());
        setDefaultTargetDataSource(masterDataSource);
    }

    @Override
    protected Object determineCurrentLookupKey() {
        // Not used — we override determineTargetDataSource() directly
        return TenantContext.getCurrentTenant();
    }

    @Override
    protected DataSource determineTargetDataSource() {
        String tenant = TenantContext.getCurrentTenant();
        if (tenant == null) {
            return masterDataSource;
        }
        return manager.getDataSource(tenant);
    }
}
