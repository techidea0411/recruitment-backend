package com.company.recruitment.controller;

import com.company.recruitment.dto.ApiResponse;
import com.company.recruitment.dto.TenantDto;
import com.company.recruitment.dto.TenantRequest;
import com.company.recruitment.service.TenantProvisioningService;
import com.company.recruitment.tenant.TenantContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin-only REST API for tenant lifecycle management.
 *
 * All endpoints intentionally clear the TenantContext so that repository
 * calls go to the master datasource (where the 'tenants' table lives).
 *
 * Base URL: POST/GET /api/v1/admin/tenants
 */
@RestController
@RequestMapping("/api/v1/admin/tenants")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class TenantController {

    private final TenantProvisioningService tenantService;

    /** Create a new tenant and provision its database schema. */
    @PostMapping
    public ResponseEntity<ApiResponse<TenantDto>> createTenant(@Valid @RequestBody TenantRequest request) {
        TenantContext.clear();          // always use master for tenant management
        TenantDto dto = tenantService.createTenant(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(dto, "Tenant provisioned successfully"));
    }

    /** List all tenants. */
    @GetMapping
    public ResponseEntity<ApiResponse<List<TenantDto>>> listTenants() {
        TenantContext.clear();
        return ResponseEntity.ok(ApiResponse.success(tenantService.listTenants(), "Tenants retrieved"));
    }

    /** Get a single tenant. */
    @GetMapping("/{tenantId}")
    public ResponseEntity<ApiResponse<TenantDto>> getTenant(@PathVariable String tenantId) {
        TenantContext.clear();
        return ResponseEntity.ok(ApiResponse.success(tenantService.getTenant(tenantId), "Tenant retrieved"));
    }

    /** Activate a tenant. */
    @PatchMapping("/{tenantId}/activate")
    public ResponseEntity<ApiResponse<TenantDto>> activate(@PathVariable String tenantId) {
        TenantContext.clear();
        return ResponseEntity.ok(ApiResponse.success(tenantService.setActive(tenantId, true), "Tenant activated"));
    }

    /** Deactivate a tenant. */
    @PatchMapping("/{tenantId}/deactivate")
    public ResponseEntity<ApiResponse<TenantDto>> deactivate(@PathVariable String tenantId) {
        TenantContext.clear();
        return ResponseEntity.ok(ApiResponse.success(tenantService.setActive(tenantId, false), "Tenant deactivated"));
    }

    /** Re-run Flyway migrations on an existing tenant schema (schema upgrade). */
    @PostMapping("/{tenantId}/reprovision")
    public ResponseEntity<ApiResponse<Void>> reprovision(@PathVariable String tenantId) {
        TenantContext.clear();
        tenantService.reprovision(tenantId);
        return ResponseEntity.ok(ApiResponse.success(null, "Tenant reprovisioned"));
    }
}
