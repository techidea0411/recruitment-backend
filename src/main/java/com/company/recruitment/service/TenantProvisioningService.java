package com.company.recruitment.service;

import com.company.recruitment.dto.TenantDto;
import com.company.recruitment.dto.TenantRequest;

import java.util.List;

public interface TenantProvisioningService {

    /** Create tenant record + provision DB schema + run Flyway migrations. */
    TenantDto createTenant(TenantRequest request);

    /** List all tenants (master schema access). */
    List<TenantDto> listTenants();

    /** Get single tenant by id. */
    TenantDto getTenant(String tenantId);

    /** Activate / deactivate a tenant. */
    TenantDto setActive(String tenantId, boolean active);

    /** Re-run Flyway migrations on an existing tenant schema (useful for upgrades). */
    void reprovision(String tenantId);
}
