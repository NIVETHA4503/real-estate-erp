-- =============================================================================
-- Real Estate ERP - Foundation schema
-- Business module tables will be added in subsequent migrations.
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Example audit trail table for platform-level audit events (optional foundation)
CREATE TABLE IF NOT EXISTS audit_log (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    action          VARCHAR(100)  NOT NULL,
    resource        VARCHAR(150)  NOT NULL,
    actor           VARCHAR(100)  NOT NULL,
    details         TEXT,
    metadata_json   TEXT,
    occurred_at     TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_date    TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100)  NOT NULL DEFAULT 'SYSTEM',
    modified_date   TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    modified_by     VARCHAR(100)  NOT NULL DEFAULT 'SYSTEM',
    active          BOOLEAN       NOT NULL DEFAULT TRUE,
    deleted         BOOLEAN       NOT NULL DEFAULT FALSE,
    version         BIGINT        NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_audit_log_occurred_at ON audit_log (occurred_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_log_actor ON audit_log (actor);
CREATE INDEX IF NOT EXISTS idx_audit_log_resource ON audit_log (resource);

COMMENT ON TABLE audit_log IS 'Platform audit trail foundation table';
