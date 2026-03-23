package com.company.recruitment.service.impl;

import com.company.recruitment.dto.TenantDto;
import com.company.recruitment.dto.TenantRequest;
import com.company.recruitment.entity.Tenant;
import com.company.recruitment.exception.BadRequestException;
import com.company.recruitment.exception.DuplicateResourceException;
import com.company.recruitment.exception.ResourceNotFoundException;
import com.company.recruitment.repository.TenantRepository;
import com.company.recruitment.service.TenantProvisioningService;
import com.company.recruitment.tenant.TenantDataSourceManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TenantProvisioningServiceImpl implements TenantProvisioningService {

    private final TenantRepository tenantRepository;
    private final TenantDataSourceManager dataSourceManager;

    @Override
    @Transactional
    public TenantDto createTenant(TenantRequest request) {
        if (tenantRepository.existsById(request.getId())) {
            throw new DuplicateResourceException("Tenant '" + request.getId() + "' already exists");
        }

        String schema = TenantDataSourceManager.schemaName(request.getId());

        Tenant tenant = Tenant.builder()
                .id(request.getId())
                .name(request.getName())
                .contactEmail(request.getContactEmail())
                .dbSchema(schema)
                .active(true)
                .provisioned(false)
                .build();

        tenant = tenantRepository.save(tenant);
        log.info("Tenant record created: id='{}' schema='{}'", tenant.getId(), schema);

        // Provision the DB schema and run Flyway V1 migrations
        try {
            dataSourceManager.provision(request.getId());
            tenant.setProvisioned(true);
            tenant = tenantRepository.save(tenant);
        } catch (Exception e) {
            log.error("Failed to provision tenant '{}': {}", request.getId(), e.getMessage(), e);
            throw new BadRequestException("Tenant record created but schema provisioning failed: " + e.getMessage());
        }

        return toDto(tenant);
    }

    @Override
    public List<TenantDto> listTenants() {
        return tenantRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public TenantDto getTenant(String tenantId) {
        return toDto(findOrThrow(tenantId));
    }

    @Override
    @Transactional
    public TenantDto setActive(String tenantId, boolean active) {
        Tenant tenant = findOrThrow(tenantId);
        tenant.setActive(active);
        return toDto(tenantRepository.save(tenant));
    }

    @Override
    public void reprovision(String tenantId) {
        Tenant tenant = findOrThrow(tenantId);
        dataSourceManager.provision(tenantId);
        log.info("Re-provisioned tenant='{}'", tenantId);
        if (!tenant.isProvisioned()) {
            tenant.setProvisioned(true);
            tenantRepository.save(tenant);
        }
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Tenant findOrThrow(String tenantId) {
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + tenantId));
    }

    private TenantDto toDto(Tenant t) {
        return TenantDto.builder()
                .id(t.getId())
                .name(t.getName())
                .contactEmail(t.getContactEmail())
                .dbSchema(t.getDbSchema())
                .active(t.isActive())
                .provisioned(t.isProvisioned())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }
}
