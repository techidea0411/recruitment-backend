package com.company.recruitment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * DataSourceAutoConfiguration   — excluded because MultiTenancyConfig manually creates
 *                                  masterDataSource + TenantRoutingDataSource (@Primary).
 * FlywayAutoConfiguration       — excluded because MultiTenancyConfig runs Flyway only on
 *                                  the master schema; tenant schemas are migrated on demand.
 */
@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class,
        FlywayAutoConfiguration.class
})
public class RecruitmentApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecruitmentApplication.class, args);
    }
}
