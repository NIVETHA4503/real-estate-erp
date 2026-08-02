-- =============================================================================
-- IAM schema: users, roles, permissions, refresh tokens
-- =============================================================================

CREATE TABLE app_user (
    id                      BIGSERIAL PRIMARY KEY,
    public_id               UUID         NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    company_id              BIGINT       NOT NULL REFERENCES company (id),
    username                VARCHAR(100) NOT NULL,
    email                   VARCHAR(150) NOT NULL,
    password_hash           VARCHAR(255) NOT NULL,
    first_name              VARCHAR(100) NOT NULL,
    last_name               VARCHAR(100) NOT NULL,
    mobile                  VARCHAR(20),
    status                  VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    last_login_at           TIMESTAMPTZ,
    failed_login_attempts   INT          NOT NULL DEFAULT 0,
    locked_until            TIMESTAMPTZ,
    password_changed_at     TIMESTAMPTZ,
    created_date            TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by              VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    modified_date           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    modified_by             VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    active                  BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at              TIMESTAMPTZ,
    deleted_by              VARCHAR(100),
    version                 BIGINT       NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX uk_app_user_company_username_active
    ON app_user (company_id, username)
    WHERE deleted_at IS NULL;

CREATE UNIQUE INDEX uk_app_user_company_email_active
    ON app_user (company_id, email)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_app_user_company ON app_user (company_id);
CREATE INDEX idx_app_user_public_id ON app_user (public_id);

CREATE TABLE role (
    id              BIGSERIAL PRIMARY KEY,
    public_id       UUID         NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    company_id      BIGINT       REFERENCES company (id),
    code            VARCHAR(50)  NOT NULL,
    name            VARCHAR(150) NOT NULL,
    description     VARCHAR(500),
    system_role     BOOLEAN      NOT NULL DEFAULT FALSE,
    created_date    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    modified_date   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    modified_by     VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at      TIMESTAMPTZ,
    deleted_by      VARCHAR(100),
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX uk_role_global_code
    ON role (code)
    WHERE company_id IS NULL AND deleted_at IS NULL;

CREATE UNIQUE INDEX uk_role_tenant_code
    ON role (company_id, code)
    WHERE company_id IS NOT NULL AND deleted_at IS NULL;

CREATE TABLE permission (
    id              BIGSERIAL PRIMARY KEY,
    public_id       UUID         NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    company_id      BIGINT       REFERENCES company (id),
    code            VARCHAR(100) NOT NULL,
    name            VARCHAR(150) NOT NULL,
    module          VARCHAR(100) NOT NULL,
    description     VARCHAR(500),
    created_date    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    modified_date   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    modified_by     VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at      TIMESTAMPTZ,
    deleted_by      VARCHAR(100),
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX uk_permission_code
    ON permission (code)
    WHERE deleted_at IS NULL;

CREATE TABLE user_role (
    user_id BIGINT NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES role (id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE role_permission (
    role_id       BIGINT NOT NULL REFERENCES role (id) ON DELETE CASCADE,
    permission_id BIGINT NOT NULL REFERENCES permission (id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE refresh_token (
    id              BIGSERIAL PRIMARY KEY,
    public_id       UUID         NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    company_id      BIGINT       NOT NULL REFERENCES company (id),
    user_id         BIGINT       NOT NULL REFERENCES app_user (id),
    token_hash      VARCHAR(128) NOT NULL UNIQUE,
    expires_at      TIMESTAMPTZ  NOT NULL,
    revoked_at      TIMESTAMPTZ,
    replaced_by     VARCHAR(128),
    ip_address      VARCHAR(45),
    user_agent      VARCHAR(500),
    created_date    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by      VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    modified_date   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    modified_by     VARCHAR(100) NOT NULL DEFAULT 'SYSTEM',
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted_at      TIMESTAMPTZ,
    deleted_by      VARCHAR(100),
    version         BIGINT       NOT NULL DEFAULT 0
);

CREATE INDEX idx_refresh_token_user ON refresh_token (user_id);
CREATE INDEX idx_refresh_token_company ON refresh_token (company_id);
CREATE INDEX idx_refresh_token_expires ON refresh_token (expires_at);
