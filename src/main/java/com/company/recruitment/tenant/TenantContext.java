package com.company.recruitment.tenant;

/**
 * Holds the current tenant identifier in a ThreadLocal.
 * Cleared at the end of each request by TenantResolutionFilter.
 */
public final class TenantContext {

    public static final String MASTER_TENANT = "default";

    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {}

    public static void setCurrentTenant(String tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    public static String getCurrentTenant() {
        return CURRENT_TENANT.get();
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
