-- ============================================================
-- V2: Tenant registry (master schema only)
-- This migration runs ONLY on the master 'recruitment' schema.
-- Tenant schemas run only V1 (db/migration/V1__init_schema.sql).
-- ============================================================

CREATE TABLE IF NOT EXISTS tenants (
    id           VARCHAR(50)  PRIMARY KEY,
    name         VARCHAR(200) NOT NULL,
    contact_email VARCHAR(255),
    db_schema    VARCHAR(100) NOT NULL,
    active       BOOLEAN      NOT NULL DEFAULT TRUE,
    provisioned  BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_tenants_active ON tenants (active);

-- Insert a "default" tenant that maps to the master recruitment schema.
-- This lets existing users (e.g. admin@recruitment.com) keep working
-- without supplying an X-Tenant-ID header.
INSERT INTO tenants (id, name, contact_email, db_schema, active, provisioned)
VALUES ('default', 'Default Tenant', 'admin@recruitment.com', 'recruitment', true, true)
ON CONFLICT (id) DO NOTHING;
