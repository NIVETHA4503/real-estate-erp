-- =============================================================================
-- Real Estate ERP - Foundation schema (multi-tenant)
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- -----------------------------------------------------------------------------
-- Company (tenant root)
-- -----------------------------------------------------------------------------
CREATE TABLE company (
    id                      BIGSERIAL PRIMARY KEY,
    public_id               UUID         NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    company_id              BIGINT       NULL REFERENCES company (id),
    company_code            VARCHAR(50)  NOT NULL,
    company_name            VARCHAR(200) NOT NULL,
    gst_number              VARCHAR(30),
    pan_number              VARCHAR(20),
    email                   VARCHAR(150),
    mobile                  VARCHAR(20),
    website                 VARCHAR(200),
    address                 VARCHAR(500),
    city                    VARCHAR(100),
    state                   VARCHAR(100),
    country                 VARCHAR(100),
    pincode                 VARCHAR(20),
    timezone                VARCHAR(50)  NOT NULL DEFAULT 'UTC',
    currency                VARCHAR(10)  NOT NULL DEFAULT 'INR',
    subscription_plan       VARCHAR(30)  NOT NULL DEFAULT 'FREE',
    subscription_start_date DATE,
    subscription_end_date   DATE,
    status                  VARCHAR(30)  NOT NULL DEFAULT 'TRIAL',
    created_date            TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by              VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    modified_date           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    modified_by             VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    active                  BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at              TIMESTAMPTZ,
    deleted_by              VARCHAR(100),
    version                 BIGINT       NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX uk_company_code_not_deleted ON company (company_code) WHERE deleted_at IS NULL;
CREATE INDEX idx_company_public_id ON company (public_id);
CREATE INDEX idx_company_status ON company (status);

-- -----------------------------------------------------------------------------
-- Audit log (data change trail)
-- -----------------------------------------------------------------------------
CREATE TABLE audit_log (
    id              BIGSERIAL PRIMARY KEY,
    public_id       UUID         NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    company_id      BIGINT       REFERENCES company (id),
    module          VARCHAR(100) NOT NULL,
    entity_name     VARCHAR(150) NOT NULL,
    operation       VARCHAR(50)  NOT NULL,
    old_value       TEXT,
    new_value       TEXT,
    performed_by    VARCHAR(100) NOT NULL,
    performed_date  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    ip_address      VARCHAR(45)
);

CREATE INDEX idx_audit_log_company ON audit_log (company_id);
CREATE INDEX idx_audit_log_performed_date ON audit_log (performed_date DESC);
CREATE INDEX idx_audit_log_entity ON audit_log (entity_name);

-- -----------------------------------------------------------------------------
-- Activity log (user actions)
-- -----------------------------------------------------------------------------
CREATE TABLE activity_log (
    id              BIGSERIAL PRIMARY KEY,
    public_id       UUID         NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    company_id      BIGINT       REFERENCES company (id),
    activity_type   VARCHAR(50)  NOT NULL,
    module          VARCHAR(100),
    description     VARCHAR(500),
    performed_by    VARCHAR(100) NOT NULL,
    performed_date  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    ip_address      VARCHAR(45),
    user_agent      VARCHAR(500),
    metadata_json   TEXT
);

CREATE INDEX idx_activity_log_company ON activity_log (company_id);
CREATE INDEX idx_activity_log_type ON activity_log (activity_type);
CREATE INDEX idx_activity_log_performed_date ON activity_log (performed_date DESC);

-- -----------------------------------------------------------------------------
-- Application configuration
-- -----------------------------------------------------------------------------
CREATE TABLE application_config (
    id              BIGSERIAL PRIMARY KEY,
    public_id       UUID         NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    company_id      BIGINT       REFERENCES company (id),
    config_key      VARCHAR(100) NOT NULL,
    config_value    VARCHAR(2000) NOT NULL,
    description     VARCHAR(500),
    value_type      VARCHAR(30)  NOT NULL DEFAULT 'STRING',
    editable        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_date    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    modified_date   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    modified_by     VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at      TIMESTAMPTZ,
    deleted_by      VARCHAR(100),
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX uk_app_config_global_key
    ON application_config (config_key)
    WHERE company_id IS NULL AND deleted_at IS NULL;

CREATE UNIQUE INDEX uk_app_config_tenant_key
    ON application_config (company_id, config_key)
    WHERE company_id IS NOT NULL AND deleted_at IS NULL;

CREATE INDEX idx_app_config_key ON application_config (config_key);

-- -----------------------------------------------------------------------------
-- Geographic lookups
-- -----------------------------------------------------------------------------
CREATE TABLE country (
    id              BIGSERIAL PRIMARY KEY,
    public_id       UUID         NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    company_id      BIGINT       REFERENCES company (id),
    code            VARCHAR(10)  NOT NULL UNIQUE,
    name            VARCHAR(150) NOT NULL,
    phone_code      VARCHAR(10),
    currency_code   VARCHAR(10),
    created_date    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    modified_date   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    modified_by     VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at      TIMESTAMPTZ,
    deleted_by      VARCHAR(100),
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE state (
    id              BIGSERIAL PRIMARY KEY,
    public_id       UUID         NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    company_id      BIGINT       REFERENCES company (id),
    country_id      BIGINT       NOT NULL REFERENCES country (id),
    code            VARCHAR(20)  NOT NULL,
    name            VARCHAR(150) NOT NULL,
    created_date    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    modified_date   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    modified_by     VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at      TIMESTAMPTZ,
    deleted_by      VARCHAR(100),
    version         BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_state_country_code UNIQUE (country_id, code)
);

CREATE TABLE district (
    id              BIGSERIAL PRIMARY KEY,
    public_id       UUID         NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    company_id      BIGINT       REFERENCES company (id),
    state_id        BIGINT       NOT NULL REFERENCES state (id),
    code            VARCHAR(20)  NOT NULL,
    name            VARCHAR(150) NOT NULL,
    created_date    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    modified_date   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    modified_by     VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at      TIMESTAMPTZ,
    deleted_by      VARCHAR(100),
    version         BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_district_state_code UNIQUE (state_id, code)
);

-- -----------------------------------------------------------------------------
-- Generic lookup values (Gender, Document Type, Payment Mode, ...)
-- -----------------------------------------------------------------------------
CREATE TABLE lookup_value (
    id              BIGSERIAL PRIMARY KEY,
    public_id       UUID         NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    company_id      BIGINT       REFERENCES company (id),
    category        VARCHAR(50)  NOT NULL,
    code            VARCHAR(50)  NOT NULL,
    name            VARCHAR(150) NOT NULL,
    description     VARCHAR(500),
    sort_order      INT          NOT NULL DEFAULT 0,
    system_defined  BOOLEAN      NOT NULL DEFAULT FALSE,
    created_date    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    modified_date   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    modified_by     VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at      TIMESTAMPTZ,
    deleted_by      VARCHAR(100),
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX uk_lookup_global_category_code
    ON lookup_value (category, code)
    WHERE company_id IS NULL AND deleted_at IS NULL;

CREATE UNIQUE INDEX uk_lookup_tenant_category_code
    ON lookup_value (company_id, category, code)
    WHERE company_id IS NOT NULL AND deleted_at IS NULL;

CREATE INDEX idx_lookup_category ON lookup_value (category);
